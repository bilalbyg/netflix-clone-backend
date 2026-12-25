package com.netflixclone.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

class LoginAttemptsTest {

	private static final String ADA = "ada@example.com";

	private final MovableClock clock = new MovableClock();
	private final LoginAttempts attempts = new LoginAttempts(clock, 5, Duration.ofMinutes(15));

	private void useAllAttempts(String email) {
		for (int i = 0; i < 5; i++) {
			assertThat(attempts.tryAttempt(email)).isTrue();
		}
	}

	@Test
	void should_allow_five_attempts_and_reject_the_sixth() {
		// Given
		useAllAttempts(ADA);

		// When / Then
		assertThat(attempts.tryAttempt(ADA)).isFalse();
	}

	@Test
	void should_count_every_email_separately() {
		// Given
		useAllAttempts(ADA);

		// When / Then
		assertThat(attempts.tryAttempt("grace@example.com")).isTrue();
	}

	@Test
	void should_still_reject_just_before_the_window_ends() {
		// Given
		useAllAttempts(ADA);

		// When
		clock.advance(Duration.ofMinutes(15).minusSeconds(1));

		// Then
		assertThat(attempts.tryAttempt(ADA)).isFalse();
	}

	@Test
	void should_start_again_from_zero_when_fifteen_minutes_have_passed() {
		// Given
		useAllAttempts(ADA);

		// When
		clock.advance(Duration.ofMinutes(15));

		// Then
		useAllAttempts(ADA);
		assertThat(attempts.tryAttempt(ADA)).isFalse();
	}

	@Test
	void should_forget_the_attempts_after_a_successful_login() {
		// Given
		useAllAttempts(ADA);

		// When
		attempts.reset(ADA);

		// Then
		useAllAttempts(ADA);
	}

	@RepeatedTest(50)
	void should_allow_exactly_five_when_many_attempts_arrive_at_the_same_time() throws Exception {
		// Given fifty threads that wait at the same starting line
		int threads = 50;
		CountDownLatch ready = new CountDownLatch(threads);
		CountDownLatch start = new CountDownLatch(1);
		int allowed = 0;

		try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
			List<Future<Boolean>> results = new ArrayList<>();
			for (int i = 0; i < threads; i++) {
				results.add(pool.submit(() -> {
					ready.countDown();
					start.await();
					return attempts.tryAttempt(ADA);
				}));
			}

			// When they all start together
			ready.await();
			start.countDown();
			for (Future<Boolean> result : results) {
				if (result.get(10, TimeUnit.SECONDS)) {
					allowed++;
				}
			}
		}

		// Then
		assertThat(allowed).isEqualTo(5);
	}

	/** Lets a test move time forward without waiting. */
	private static class MovableClock extends Clock {

		private volatile Instant now = Instant.parse("2026-01-01T00:00:00Z");

		void advance(Duration duration) {
			now = now.plus(duration);
		}

		@Override
		public Instant instant() {
			return now;
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}
	}
}
