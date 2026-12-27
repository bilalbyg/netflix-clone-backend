package com.netflixclone.identity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class SignedInAccountTest {

	@Test
	void should_read_the_account_id_from_the_access_token() {
		// Given
		UUID accountId = UUID.randomUUID();
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").subject(accountId.toString()).build();

		// When / Then
		assertThat(SignedInAccount.from(jwt).id()).isEqualTo(accountId);
	}
}
