package com.netflixclone.identity;

import static com.netflixclone.identity.AuthRequests.atOnce;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The exercise in docs/learning/password-reset-race.md. Red until ResetPassword.reset is fixed. */
@Tag("exercise")
class PasswordResetRaceTest extends IdentityApiTest {

	private int reset(String token, String password) throws Exception {
		return mvc.perform(json("/api/v1/auth/password/reset",
				"{\"token\": \"%s\", \"newPassword\": \"%s\"}".formatted(token, password)))
				.andReturn().getResponse().getStatus();
	}

	@Test
	void should_reset_the_password_only_once_when_the_same_token_arrives_twice() throws Exception {
		// Given
		register();
		mails.waitForMail(email, 1);
		mvc.perform(json("/api/v1/auth/password/forgot", "{\"email\": \"" + email + "\"}"));
		String token = mails.waitForResetToken(email, 2);

		// When
		List<Integer> answers = atOnce(List.of(
				() -> reset(token, "password-of-a"),
				() -> reset(token, "password-of-b")));

		// Then
		assertThat(answers).containsExactlyInAnyOrder(204, 400);
	}
}
