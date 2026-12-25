package com.netflixclone.identity.internal;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Counts attempts per key, for example per email, and allows only a limited number of them in a time window.
 */
class LoginAttempts {

    private final int limit;
    private final Duration windowLength;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final Object lock = new Object();
    private Instant nextCleanup = Instant.MIN;

    /**
     * How many attempts a key used, and when its window started.
     */
    private record Window(int count, Instant startedAt) {
    }

    private final Clock clock;

    LoginAttempts(Clock clock, int limit, Duration windowLength) {
        this.clock = clock;
        this.limit = limit;
        this.windowLength = windowLength;
    }

    /**
     * Uses up one attempt. Returns false when none is left.
     */
    boolean tryAttempt(String key) {
        Instant now = clock.instant();
        synchronized (lock) {
            forgetOldWindows(now);
            Window window = windows.get(key);
            if (window == null || isOver(window, now)) {
                window = new Window(0, now);
            }

            if (window.count >= limit) {
                return false;
            }

            windows.put(key, new Window(window.count() + 1, window.startedAt));
        }
        return true;
    }

    /**
     * Forgets the attempts of a key, called after a successful login.
     */
    void reset(String key) {
        synchronized (lock) {
            windows.remove(key);
        }
    }

    /**
     * Keeps the map small. Runs once per window length, so most attempts do not pay for it. Call it only
     * inside the lock.
     */
    private void forgetOldWindows(Instant now) {
        if (now.isBefore(nextCleanup)) {
            return;
        }
        windows.values().removeIf(window -> isOver(window, now));
        nextCleanup = now.plus(windowLength);
    }

    private boolean isOver(Window window, Instant now) {
        return !now.isBefore(window.startedAt().plus(windowLength));
    }
}
