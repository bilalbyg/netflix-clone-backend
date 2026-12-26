package com.netflixclone.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EmailVerificationApiTest extends IdentityApiTest {

	private static final String RESEND = "/api/v1/me/email-verification/code";

	private boolean isVerified() {
		return jdbc.queryForObject("select email_verified_at is not null from account where email = ?", Boolean.class,
				email);
	}

	@Test
	void should_verify_the_account_with_the_code_from_the_mail() throws Exception {
		// Given
		Tokens tokens = register();
		String code = mails.waitForCode(email, 1);
		assertThat(isVerified()).isFalse();

		// When
		verify(tokens, code).andExpect(status().isNoContent());

		// Then
		assertThat(isVerified()).isTrue();
		mvc.perform(as(tokens, get("/api/v1/me"))).andExpect(jsonPath("$.emailVerified").value(true));
	}

	@Test
	void should_not_store_the_code_itself() throws Exception {
		register();
		String code = mails.waitForCode(email, 1);
		assertThat(jdbc.queryForObject("""
				select code_hash from email_verification v join account a on a.id = v.account_id where a.email = ?
				""", String.class, email)).doesNotContain(code);
	}

	@Test
	void should_refuse_a_wrong_code() throws Exception {
		Tokens tokens = register();
		verify(tokens, otherCodeThan(mails.waitForCode(email, 1)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("wrong_verification_code"));
		assertThat(isVerified()).isFalse();
	}

	@Test
	void should_refuse_even_the_right_code_after_five_wrong_ones() throws Exception {
		// Given
		Tokens tokens = register();
		String code = mails.waitForCode(email, 1);
		for (int i = 0; i < 5; i++) {
			verify(tokens, otherCodeThan(code)).andExpect(jsonPath("$.code").value("wrong_verification_code"));
		}

		// When / Then
		verify(tokens, code)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("verification_code_expired"));
		assertThat(isVerified()).isFalse();
	}

	@Test
	void should_refuse_an_expired_code() throws Exception {
		Tokens tokens = register();
		String code = mails.waitForCode(email, 1);
		jdbc.update("update email_verification set expires_at = now() - interval '1 second' "
				+ "where account_id = (select id from account where email = ?)", email);
		verify(tokens, code).andExpect(jsonPath("$.code").value("verification_code_expired"));
	}

	@Test
	void should_replace_the_old_code_when_a_new_one_is_requested() throws Exception {
		// Given
		Tokens tokens = register();
		String oldCode = mails.waitForCode(email, 1);

		// When
		mvc.perform(as(tokens, post(RESEND))).andExpect(status().isNoContent());

		// Then
		String newCode = mails.waitForCode(email, 2);
		if (!oldCode.equals(newCode)) {
			verify(tokens, oldCode).andExpect(status().isBadRequest());
		}
		verify(tokens, newCode).andExpect(status().isNoContent());
	}

	@Test
	void should_limit_how_many_mails_an_account_can_request() throws Exception {
		Tokens tokens = register();
		for (int i = 0; i < 5; i++) {
			mvc.perform(as(tokens, post(RESEND))).andExpect(status().isNoContent());
		}
		mvc.perform(as(tokens, post(RESEND)))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("too_many_attempts"));
	}

	@Test
	void should_say_that_the_account_is_already_verified_instead_of_sending_a_code() throws Exception {
		Tokens tokens = register();
		verify(tokens, mails.waitForCode(email, 1)).andExpect(status().isNoContent());
		mvc.perform(as(tokens, post(RESEND)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("email_already_verified"));
		Thread.sleep(300);
		assertThat(mails.to(email)).hasSize(1);
	}

	private void expireCode() {
		jdbc.update("update email_verification set expires_at = now() - interval '1 second' "
				+ "where account_id = (select id from account where email = ?)", email);
	}

	@Test
	void should_mail_a_new_code_on_sign_in_when_the_old_one_expired() throws Exception {
		// Given
		register();
		mails.waitForMail(email, 1);
		expireCode();

		// When
		Tokens tokens = signIn(PASSWORD, AuthRequests.PHONE);

		// Then
		verify(tokens, mails.waitForCode(email, 2)).andExpect(status().isNoContent());
	}

	@Test
	void should_keep_a_usable_code_on_sign_in() throws Exception {
		register();
		String code = mails.waitForCode(email, 1);
		Tokens tokens = signIn(PASSWORD, AuthRequests.PHONE);
		Thread.sleep(300);
		assertThat(mails.to(email)).hasSize(1);
		verify(tokens, code).andExpect(status().isNoContent());
	}

	@Test
	void should_sign_in_without_a_mail_when_the_mail_limit_is_reached() throws Exception {
		// Given
		Tokens tokens = register();
		for (int i = 0; i < 5; i++) {
			mvc.perform(as(tokens, post(RESEND))).andExpect(status().isNoContent());
		}
		mails.waitForMail(email, 6);
		expireCode();

		// When
		signIn(PASSWORD, AuthRequests.PHONE);

		// Then
		Thread.sleep(300);
		assertThat(mails.to(email)).hasSize(6);
	}

	@ParameterizedTest
	@CsvSource({"tr, doğrulama", "en, verification", "fr, vérification"})
	void should_write_the_mail_in_the_language_of_the_request(String language, String word) throws Exception {
		mvc.perform(AuthRequests.credentials("register", email, PASSWORD, AuthRequests.LAPTOP, "IOS")
				.header("Accept-Language", language)).andExpect(status().isCreated());
		assertThat(mails.waitForMail(email, 1).getText().toLowerCase()).contains(word);
	}
}
