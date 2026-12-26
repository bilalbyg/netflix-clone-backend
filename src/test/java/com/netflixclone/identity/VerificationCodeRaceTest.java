package com.netflixclone.identity;

import static com.netflixclone.identity.AuthRequests.atOnce;
import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Exercise 1 in docs/learning/identity-races.md. Red until VerifyEmail.verify is fixed. */
@Tag("exercise")
class VerificationCodeRaceTest extends IdentityApiTest {

	@Test
	void should_allow_only_five_wrong_codes_when_twenty_arrive_at_once() throws Exception {
		// Given
		Tokens tokens = register();
		String wrong = otherCodeThan(mails.waitForCode(email, 1));
		Callable<String> guess = () -> JsonPath.read(
				verify(tokens, wrong).andReturn().getResponse().getContentAsString(), "$.code");

		// When
		List<String> answers = atOnce(Collections.nCopies(20, guess));

		// Then
		assertThat(answers).filteredOn("wrong_verification_code"::equals).hasSize(5);
		assertThat(answers).filteredOn("verification_code_expired"::equals).hasSize(15);
	}
}
