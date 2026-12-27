package com.netflixclone.profile;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProfilesApiTest extends ProfileApiTest {

	@Test
	void should_show_no_profiles_for_a_new_account() throws Exception {
		mvc.perform(list(accountId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void should_create_a_profile() throws Exception {
		mvc.perform(create(accountId, body("  Ada  ", true, "BLUE")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.name").value("Ada"))
				.andExpect(jsonPath("$.isKids").value(true))
				.andExpect(jsonPath("$.avatar").value("BLUE"))
				.andExpect(jsonPath("$.accountId").doesNotExist());
	}

	@Test
	void should_list_the_profiles_in_the_order_they_were_created() throws Exception {
		// Given
		for (String name : new String[] {"Zoe", "Ada", "Mia"}) {
			mvc.perform(create(accountId, body(name))).andExpect(status().isCreated());
		}

		// When / Then
		mvc.perform(list(accountId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].name", contains("Zoe", "Ada", "Mia")));
	}

	@Test
	void should_not_show_the_profiles_of_another_account() throws Exception {
		// Given
		mvc.perform(create(accountId, body("Ada"))).andExpect(status().isCreated());

		// When / Then
		mvc.perform(list(UUID.randomUUID()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void should_accept_a_name_of_fifty_characters() throws Exception {
		mvc.perform(create(accountId, body("a".repeat(50)))).andExpect(status().isCreated());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{\"name\": \"   \", \"isKids\": false, \"avatar\": \"BLUE\"}",
			"{\"name\": \"a\\u0000b\", \"isKids\": false, \"avatar\": \"BLUE\"}",
			"{\"name\": \"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\", \"isKids\": false, \"avatar\": \"BLUE\"}",
			"{\"isKids\": false, \"avatar\": \"BLUE\"}",
			"{\"name\": \"Ada\", \"avatar\": \"BLUE\"}",
			"{\"name\": \"Ada\", \"isKids\": false}",
			"{\"name\": \"Ada\", \"isKids\": false, \"avatar\": \"DRAGON\"}"})
	void should_refuse_an_invalid_profile(String invalid) throws Exception {
		mvc.perform(create(accountId, invalid)).andExpect(status().isBadRequest());
	}

	@Test
	void should_refuse_a_request_without_a_token() throws Exception {
		mvc.perform(get(PATH))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("not_signed_in"));
	}

	@Test
	void should_refuse_an_account_with_an_unverified_email() throws Exception {
		mvc.perform(get(PATH).with(jwt().jwt(token -> token.subject(accountId.toString())).authorities()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("email_not_verified"));
	}
}
