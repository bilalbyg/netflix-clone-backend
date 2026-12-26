package com.netflixclone.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;

import com.netflixclone.TestcontainersConfiguration;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/** Exercise 2 in docs/learning/identity-races.md. Red until EndAccountSessions is fixed. */
@Tag("integration")
@Tag("exercise")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SignOutEverywhereMeetsRefreshTest {

	private Account account;

	@Autowired
	RegisterAccount registerAccount;

	@Autowired
	StartSession startSession;

	@Autowired
	RefreshSession refreshSession;

	@Autowired
	EndAccountSessions endAccountSessions;

	@Autowired
	TransactionTemplate transaction;

	@Autowired
	JdbcTemplate jdbc;

	@BeforeEach
	void createAccount() {
		account = registerAccount.register(UUID.randomUUID() + "@example.com", "correct-horse");
	}

	@AfterEach
	void deleteAccount() {
		jdbc.update("delete from account where id = ?", account.getId());
	}

	@Test
	void should_leave_no_session_when_a_device_refreshes_at_the_same_moment() throws Exception {
		// Given
		String token = startSession.start(account, new DeviceRequest(UUID.randomUUID(), Platform.WEB, "1.0.0"))
				.refreshToken();
		CountDownLatch refreshed = new CountDownLatch(1);
		CountDownLatch mayCommit = new CountDownLatch(1);

		try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
			// When a refresh has added a new token but has not committed yet
			Future<?> refresh = pool.submit(() -> transaction.executeWithoutResult(status -> {
				assertThat(refreshSession.refresh(token)).isPresent();
				refreshed.countDown();
				await(mayCommit);
			}));
			Future<?> signOut;
			try {
				await(refreshed);
				// and the user signs out everywhere
				signOut = pool.submit(() -> endAccountSessions.endAll(account.getId()));
				waitUntilSomeoneWaitsForALock();
			}
			finally {
				mayCommit.countDown();
			}
			refresh.get(10, TimeUnit.SECONDS);
			signOut.get(10, TimeUnit.SECONDS);
		}

		// Then
		assertThat(jdbc.queryForObject("select count(*) from refresh_token t join device d on d.id = t.device_id "
				+ "where d.account_id = ?", Integer.class, account.getId())).isZero();
	}

	private static void await(CountDownLatch latch) {
		try {
			assertThat(latch.await(10, TimeUnit.SECONDS)).isTrue();
		}
		catch (InterruptedException e) {
			throw new IllegalStateException(e);
		}
	}

	private void waitUntilSomeoneWaitsForALock() throws InterruptedException {
		Instant end = Instant.now().plus(Duration.ofSeconds(10));
		while (jdbc.queryForObject("select count(*) from pg_stat_activity where datname = current_database() "
				+ "and wait_event_type = 'Lock'", Integer.class) == 0) {
			assertThat(Instant.now()).as("the sign out never waited for the refresh").isBefore(end);
			Thread.sleep(20);
		}
	}
}
