package com.netflixclone.identity;

import static com.netflixclone.identity.AuthRequests.PHONE;
import static com.netflixclone.identity.AuthRequests.credentials;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class PasswordApiTest extends IdentityApiTest {

	private static final String NEW_PASSWORD = "battery-staple";

	private ResultActions change(Tokens tokens, String current, String next) throws Exception {
		return mvc.perform(as(tokens, json("/api/v1/me/password",
				"{\"currentPassword\": \"%s\", \"newPassword\": \"%s\"}".formatted(current, next))));
	}

	private ResultActions forgot(String address) throws Exception {
		return mvc.perform(json("/api/v1/auth/password/forgot", "{\"email\": \"" + address + "\"}"));
	}

	private ResultActions reset(String token, String password) throws Exception {
		return mvc.perform(json("/api/v1/auth/password/reset",
				"{\"token\": \"%s\", \"newPassword\": \"%s\"}".formatted(token, password)));
	}

	private void expectSignIn(String password, int expected) throws Exception {
		mvc.perform(credentials("login", email, password, PHONE, "IOS")).andExpect(status().is(expected));
	}

	@Test
	void should_end_the_sessions_of_all_devices() throws Exception {
		// Given
		Tokens laptop = register();
		Tokens phone = signIn(PASSWORD, PHONE);

		// When
		mvc.perform(as(laptop, delete("/api/v1/me/sessions")))
				.andExpect(status().isNoContent())
				.andExpect(cookie().maxAge("refresh_token", 0));

		// Then
		refresh(laptop.refresh()).andExpect(status().isUnauthorized());
		refresh(phone.refresh()).andExpect(status().isUnauthorized());
	}

	@Test
	void should_change_the_password_and_keep_only_this_device_signed_in() throws Exception {
		// Given
		Tokens laptop = register();
		Tokens phone = signIn(PASSWORD, PHONE);

		// When
		change(laptop, PASSWORD, NEW_PASSWORD).andExpect(status().isNoContent());

		// Then
		refresh(laptop.refresh()).andExpect(status().isOk());
		refresh(phone.refresh()).andExpect(status().isUnauthorized());
		expectSignIn(PASSWORD, 401);
		expectSignIn(NEW_PASSWORD, 200);
	}

	@Test
	void should_not_change_the_password_without_the_current_one() throws Exception {
		Tokens tokens = register();
		change(tokens, "wrong-password", NEW_PASSWORD)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("wrong_password"));
		change(tokens, PASSWORD, "short").andExpect(status().isBadRequest());
		change(tokens, PASSWORD, "ü".repeat(37)).andExpect(status().isBadRequest());
		expectSignIn(PASSWORD, 200);
	}

	@Test
	void should_limit_guesses_of_the_current_password() throws Exception {
		Tokens tokens = register();
		for (int i = 0; i < 5; i++) {
			change(tokens, "wrong-password", NEW_PASSWORD).andExpect(status().isBadRequest());
		}
		change(tokens, PASSWORD, NEW_PASSWORD).andExpect(status().isTooManyRequests());
	}

	@Test
	void should_reset_the_password_with_the_link_from_the_mail() throws Exception {
		// Given
		Tokens laptop = register();
		mails.waitForMail(email, 1);

		// When
		forgot("  " + email.toUpperCase() + " ").andExpect(status().isNoContent());
		reset(mails.waitForResetToken(email, 2), NEW_PASSWORD).andExpect(status().isNoContent());

		// Then
		refresh(laptop.refresh()).andExpect(status().isUnauthorized());
		expectSignIn(PASSWORD, 401);
		expectSignIn(NEW_PASSWORD, 200);
		// The link proves that the mailbox belongs to the user.
		assertThat(jdbc.queryForObject("select email_verified_at is not null from account where email = ?",
				Boolean.class, email)).isTrue();
	}

	@Test
	void should_let_the_owner_sign_in_after_a_reset_when_the_login_attempts_were_used_up() throws Exception {
		// Given
		register();
		mails.waitForMail(email, 1);
		for (int i = 0; i < 5; i++) {
			expectSignIn("wrong-password", 401);
		}
		expectSignIn(PASSWORD, 429);
		forgot(email);

		// When
		reset(mails.waitForResetToken(email, 2), NEW_PASSWORD).andExpect(status().isNoContent());

		// Then
		expectSignIn(NEW_PASSWORD, 200);
	}

	@Test
	void should_accept_a_reset_link_only_once() throws Exception {
		register();
		mails.waitForMail(email, 1);
		forgot(email);
		String token = mails.waitForResetToken(email, 2);
		reset(token, NEW_PASSWORD).andExpect(status().isNoContent());
		reset(token, "another-password")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("invalid_reset_token"));
		expectSignIn(NEW_PASSWORD, 200);
	}

	@Test
	void should_close_reset_links_when_the_password_is_changed() throws Exception {
		// Given
		Tokens tokens = register();
		mails.waitForMail(email, 1);
		forgot(email);
		String token = mails.waitForResetToken(email, 2);

		// When
		change(tokens, PASSWORD, NEW_PASSWORD).andExpect(status().isNoContent());

		// Then
		reset(token, "password-of-a-stranger").andExpect(jsonPath("$.code").value("invalid_reset_token"));
		expectSignIn(NEW_PASSWORD, 200);
	}

	@Test
	void should_refuse_an_expired_or_unknown_reset_link() throws Exception {
		register();
		mails.waitForMail(email, 1);
		forgot(email);
		String token = mails.waitForResetToken(email, 2);
		jdbc.update("update password_reset_token set expires_at = now() - interval '1 second' "
				+ "where account_id = (select id from account where email = ?)", email);
		reset(token, NEW_PASSWORD).andExpect(jsonPath("$.code").value("invalid_reset_token"));
		reset("unknown", NEW_PASSWORD).andExpect(jsonPath("$.code").value("invalid_reset_token"));
	}

	@Test
	void should_keep_the_link_usable_when_the_new_password_is_refused() throws Exception {
		register();
		mails.waitForMail(email, 1);
		forgot(email);
		String token = mails.waitForResetToken(email, 2);
		reset(token, "short").andExpect(status().isBadRequest());
		reset(token, NEW_PASSWORD).andExpect(status().isNoContent());
	}

	@Test
	void should_answer_the_same_for_an_unknown_email() throws Exception {
		String unknown = "unknown-" + email;
		forgot(unknown).andExpect(status().isNoContent());
		Thread.sleep(300);
		assertThat(mails.to(unknown)).isEmpty();
	}

	@Test
	void should_limit_reset_mails_the_same_way_for_known_and_unknown_emails() throws Exception {
		register();
		for (String address : new String[] {email, "unknown-" + email}) {
			for (int i = 0; i < 3; i++) {
				forgot(address).andExpect(status().isNoContent());
			}
			forgot(address).andExpect(status().isTooManyRequests());
		}
	}
}
