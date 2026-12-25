package com.netflixclone.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Every unknown email and address adds a window, so windows that are over must not stay in memory. */
class LoginAttemptsMemoryTest {

	private final AtomicReference<Instant> now = new AtomicReference<>(Instant.parse("2026-01-01T00:00:00Z"));
	private final LoginAttempts attempts = new LoginAttempts(clock(), 5, Duration.ofMinutes(15));

	private Clock clock() {
		return new Clock() {
			@Override
			public Instant instant() {
				return now.get();
			}

			@Override
			public ZoneOffset getZone() {
				return ZoneOffset.UTC;
			}

			@Override
			public Clock withZone(java.time.ZoneId zone) {
				return this;
			}
		};
	}

	private Map<?, ?> windows() {
		return (Map<?, ?>) ReflectionTestUtils.getField(attempts, "windows");
	}

	@Test
	void should_forget_windows_that_are_over() {
		// Given
		for (int i = 0; i < 1000; i++) {
			attempts.tryAttempt("guess-" + i + "@example.com");
		}

		// When
		now.updateAndGet(time -> time.plus(Duration.ofMinutes(15)));
		attempts.tryAttempt("ada@example.com");

		// Then
		assertThat(windows()).hasSize(1);
	}

	@Test
	void should_keep_a_window_that_is_still_running() {
		// Given
		attempts.tryAttempt("old@example.com");
		now.updateAndGet(time -> time.plus(Duration.ofMinutes(10)));
		for (int i = 0; i < 5; i++) {
			attempts.tryAttempt("ada@example.com");
		}

		// When the first window is over, but not the one of Ada
		now.updateAndGet(time -> time.plus(Duration.ofMinutes(5)));

		// Then
		assertThat(attempts.tryAttempt("ada@example.com")).isFalse();
		assertThat(windows()).hasSize(1);
	}
}
