package com.netflixclone.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Records print every field by default, and an object can end up in a log by accident. */
class SecretsInTextTest {

	@Test
	void should_not_print_the_tokens_of_a_session() {
		// Given
		Session session = new Session(new Account("ada@example.com", "secret-hash"), Platform.IOS, "secret-access",
				"secret-refresh");

		// When / Then
		assertThat(session.toString()).contains("IOS").doesNotContain("secret");
	}

	@Test
	void should_not_print_the_tokens_of_a_session_response() {
		// Given
		SessionResponse response = new SessionResponse(new AccountResponse(UUID.randomUUID(), "ada@example.com", true),
				"secret-access", 900, "secret-refresh");

		// When / Then
		assertThat(response.toString()).contains("ada@example.com").doesNotContain("secret");
	}
}
