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

/** Not @Transactional: the two threads must see each other's commits. */
@Tag("integration")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LogoutMeetsLoginTest {

	private final DeviceRequest device = new DeviceRequest(UUID.randomUUID(), Platform.WEB, "1.0.0");
	private Account account;

	@Autowired
	RegisterAccount registerAccount;

	@Autowired
	StartSession startSession;

	@Autowired
	EndSession endSession;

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
	void should_keep_the_new_session_when_a_logout_with_the_old_token_waited_for_the_login() throws Exception {
		// Given a device that is signed in with an old token
		String oldToken = startSession.start(account, device).refreshToken();
		CountDownLatch loginHoldsTheLock = new CountDownLatch(1);
		CountDownLatch loginMayCommit = new CountDownLatch(1);

		String newToken;
		try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
			// When a login replaces the old token but has not committed yet
			Future<String> login = pool.submit(() -> transaction.execute(status -> {
				String token = startSession.start(account, device).refreshToken();
				loginHoldsTheLock.countDown();
				await(loginMayCommit);
				return token;
			}));
			Future<?> logout;
			try {
				await(loginHoldsTheLock);
				// and a logout with the old token arrives and has to wait for it
				logout = pool.submit(() -> endSession.end(oldToken));
				waitUntilSomeoneWaitsForALock();
			}
			finally {
				loginMayCommit.countDown();
			}
			newToken = login.get(10, TimeUnit.SECONDS);
			logout.get(10, TimeUnit.SECONDS);
		}

		// Then the session of the new login is still there
		assertThat(jdbc.queryForList("select token_hash from refresh_token t join device d on d.id = t.device_id "
				+ "where d.account_id = ?", String.class, account.getId()))
				.containsExactly(RefreshTokens.hash(newToken));
	}

	@Test
	void should_still_end_the_session_on_a_normal_logout() {
		// Given
		String token = startSession.start(account, device).refreshToken();

		// When
		endSession.end(token);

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

	/** Asks PostgreSQL itself, so the test does not depend on a lucky sleep. */
	private void waitUntilSomeoneWaitsForALock() throws InterruptedException {
		Instant end = Instant.now().plus(Duration.ofSeconds(10));
		while (jdbc.queryForObject("select count(*) from pg_stat_activity where datname = current_database() "
				+ "and wait_event_type = 'Lock'", Integer.class) == 0) {
			assertThat(Instant.now()).as("the logout never waited for the login").isBefore(end);
			Thread.sleep(20);
		}
	}
}
