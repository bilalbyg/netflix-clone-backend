package com.netflixclone.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RequestProtectionTest extends IdentityApiTest {

	@ParameterizedTest
	@ValueSource(strings = {"/api/v1/me", "/api/v1/catalog/rows", "/api/v1/catalog/featured", "/api/v1/anything"})
	void should_refuse_a_request_without_a_token(String path) throws Exception {
		mvc.perform(get(path))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("not_signed_in"));
	}

	@Test
	void should_refuse_a_token_that_was_changed() throws Exception {
		// Given
		Tokens tokens = register();
		String[] parts = tokens.access().split("\\.");
		String forged = parts[0] + "." + parts[1] + "." + parts[2].substring(1) + "A";

		// When / Then
		mvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + forged))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("not_signed_in"));
	}

	@Test
	void should_show_the_account_of_the_token() throws Exception {
		mvc.perform(as(register(), get("/api/v1/me")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(email))
				.andExpect(jsonPath("$.emailVerified").value(false))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());
	}

	@Test
	void should_refuse_the_token_of_a_deleted_account() throws Exception {
		// Given
		Tokens tokens = register();
		deleteAccount();

		// When / Then
		mvc.perform(as(tokens, get("/api/v1/me"))).andExpect(status().isUnauthorized());
	}

	@Test
	void should_show_the_catalog_only_after_the_email_is_verified() throws Exception {
		// Given
		Tokens tokens = register();
		mvc.perform(as(tokens, get("/api/v1/catalog/rows")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("email_not_verified"));

		// When
		verify(tokens, mails.waitForCode(email, 1)).andExpect(status().isNoContent());

		// Then the next access token opens the catalog
		Tokens renewed = tokens(refresh(tokens.refresh()).andExpect(status().isOk()));
		mvc.perform(as(renewed, get("/api/v1/catalog/rows"))).andExpect(status().isOk());
	}

	@Test
	void should_show_the_trending_row_to_visitors() throws Exception {
		mvc.perform(get("/api/v1/catalog/trending").header("Accept-Language", "tr"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.layout").value("TOP_TEN"))
				.andExpect(jsonPath("$.items").isNotEmpty());
	}
}
