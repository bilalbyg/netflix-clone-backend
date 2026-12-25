package com.netflixclone.identity;

import static com.netflixclone.identity.AuthRequests.LAPTOP;
import static com.netflixclone.identity.AuthRequests.credentials;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.netflixclone.TestcontainersConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Every test has its own addresses and emails, because the counters are kept in memory and outlive a test. */
@Tag("integration")
@SpringBootTest(properties = {
		"identity.limits.logins-per-address-and-email=2",
		"identity.limits.logins-per-address=4",
		"identity.limits.logins-per-email=3",
		"identity.limits.registrations-per-address=2"})
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class RequestLimitsApiTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	private ResultActions send(String action, String address, String email, String password) throws Exception {
		return mvc.perform(credentials(action, email, password, LAPTOP, "WEB").remoteAddress(address));
	}

	private void failToLogIn(String address, String email) throws Exception {
		send("login", address, email, "wrong-password").andExpect(status().isUnauthorized());
	}

	private static void expectTooMany(ResultActions result) throws Exception {
		result.andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.code").value("too_many_attempts"));
	}

	@Test
	void should_not_lock_the_owner_out_when_a_stranger_guesses_from_another_address() throws Exception {
		// Given
		send("register", "10.0.1.1", "owner@example.com", "correct-horse").andExpect(status().isCreated());
		failToLogIn("10.0.1.2", "owner@example.com");
		failToLogIn("10.0.1.2", "owner@example.com");
		expectTooMany(send("login", "10.0.1.2", "owner@example.com", "correct-horse"));

		// When
		send("login", "10.0.1.1", "owner@example.com", "correct-horse")
				// Then
				.andExpect(status().isOk());
	}

	@Test
	void should_limit_guesses_for_one_email_from_many_addresses() throws Exception {
		// Given
		failToLogIn("10.0.2.1", "many@example.com");
		failToLogIn("10.0.2.2", "many@example.com");
		failToLogIn("10.0.2.3", "many@example.com");

		// When / Then
		expectTooMany(send("login", "10.0.2.4", "many@example.com", "wrong-password"));
	}

	@Test
	void should_limit_an_address_that_tries_many_emails_even_if_it_signs_in_in_between() throws Exception {
		// Given an attacker with an own account
		send("register", "10.0.3.1", "attacker@example.com", "correct-horse").andExpect(status().isCreated());
		failToLogIn("10.0.3.1", "a@example.com");
		failToLogIn("10.0.3.1", "b@example.com");
		send("login", "10.0.3.1", "attacker@example.com", "correct-horse").andExpect(status().isOk());
		failToLogIn("10.0.3.1", "c@example.com");

		// When / Then
		expectTooMany(send("login", "10.0.3.1", "d@example.com", "wrong-password"));
	}

	@Test
	void should_not_believe_the_address_in_a_forwarded_header() throws Exception {
		// Given
		failToLogIn("10.0.4.1", "header@example.com");
		failToLogIn("10.0.4.1", "header@example.com");

		// When / Then
		expectTooMany(mvc.perform(credentials("login", "header@example.com", "wrong-password", LAPTOP, "WEB")
				.remoteAddress("10.0.4.1").header("X-Forwarded-For", "10.0.4.2")));
	}

	@Test
	void should_limit_the_registrations_of_an_address() throws Exception {
		// Given
		send("register", "10.0.5.1", "one@example.com", "correct-horse").andExpect(status().isCreated());
		send("register", "10.0.5.1", "two@example.com", "correct-horse").andExpect(status().isCreated());

		// When / Then
		expectTooMany(send("register", "10.0.5.1", "three@example.com", "correct-horse"));
		assertThat(jdbc.queryForObject("select count(*) from account where email = 'three@example.com'", Integer.class))
				.isZero();
		send("register", "10.0.5.2", "three@example.com", "correct-horse").andExpect(status().isCreated());
	}

	@Test
	void should_refuse_a_login_with_an_email_longer_than_any_account_has() throws Exception {
		// When
		send("login", "10.0.6.1", "a".repeat(255), "wrong-password")
				// Then
				.andExpect(status().isBadRequest());
	}
}
