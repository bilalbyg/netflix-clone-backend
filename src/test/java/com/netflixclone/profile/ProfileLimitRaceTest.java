package com.netflixclone.profile;

import static com.netflixclone.Race.atOnce;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Exercise in docs/learning/profile-limit-race.md. Red until CreateProfile.create is fixed. */
@Tag("exercise")
class ProfileLimitRaceTest extends ProfileApiTest {

	@Test
	void should_create_only_the_fifth_profile_when_ten_requests_arrive_at_once() throws Exception {
		// Given an account with room for one more profile
		for (int number = 1; number <= 4; number++) {
			mvc.perform(create(accountId, body("Profile " + number))).andExpect(status().isCreated());
		}
		Callable<Integer> request = () ->
				mvc.perform(create(accountId, body("Last one"))).andReturn().getResponse().getStatus();

		// When
		List<Integer> answers = atOnce(Collections.nCopies(10, request));

		// Then
		assertThat(answers).filteredOn(status -> status == 201).hasSize(1);
		assertThat(answers).filteredOn(status -> status == 409).hasSize(9);
		mvc.perform(list(accountId)).andExpect(jsonPath("$", hasSize(5)));
	}
}
