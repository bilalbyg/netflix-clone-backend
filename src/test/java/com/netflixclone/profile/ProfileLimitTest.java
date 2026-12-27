package com.netflixclone.profile;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProfileLimitTest extends ProfileApiTest {

	@BeforeEach
	void createFiveProfiles() throws Exception {
		for (int number = 1; number <= 5; number++) {
			mvc.perform(create(accountId, body("Profile " + number))).andExpect(status().isCreated());
		}
	}

	@Test
	void should_refuse_a_sixth_profile() throws Exception {
		// When
		mvc.perform(create(accountId, body("Profile 6")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("profile_limit_reached"));

		// Then
		mvc.perform(list(accountId)).andExpect(jsonPath("$", hasSize(5)));
	}

	@Test
	void should_count_each_account_on_its_own() throws Exception {
		mvc.perform(create(UUID.randomUUID(), body("Ada"))).andExpect(status().isCreated());
	}
}
