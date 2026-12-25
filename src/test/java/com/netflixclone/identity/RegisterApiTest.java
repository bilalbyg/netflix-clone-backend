package com.netflixclone.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.netflixclone.TestcontainersConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class RegisterApiTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	private ResultActions register(String email, String password) throws Exception {
		return mvc.perform(post("/api/v1/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email": "%s", "password": "%s", "device":
						 {"deviceId": "11111111-1111-4111-8111-111111111111", "platform": "WEB", "appVersion": "1.0.0"}}
						""".formatted(email, password)));
	}

	@Test
	void should_create_an_account_and_store_only_the_password_hash() throws Exception {
		// Given an unknown email
		// When
		register("  Ada@Example.com ", "correct-horse")
				// Then
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.account.id").isNotEmpty())
				.andExpect(jsonPath("$.account.email").value("ada@example.com"))
				.andExpect(jsonPath("$.account.password").doesNotExist())
				.andExpect(jsonPath("$.account.passwordHash").doesNotExist())
				.andExpect(jsonPath("$.accessToken").isNotEmpty());

		String hash = jdbc.queryForObject(
				"select password_hash from account where email = 'ada@example.com'", String.class);
		assertThat(new BCryptPasswordEncoder().matches("correct-horse", hash)).isTrue();
	}

	@Test
	void should_reject_an_email_that_is_already_registered() throws Exception {
		// Given
		register("ada@example.com", "correct-horse").andExpect(status().isCreated());

		// When
		register("ADA@example.com", "another-password")
				// Then
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("email_already_registered"));
	}

	@ParameterizedTest
	@CsvSource({
			"not-an-email, correct-horse",
			"'', correct-horse",
			"ada@example.com, short",
			// 37 two byte letters are 74 bytes, over the 72 that BCrypt reads
			"ada@example.com, ççççççççççççççççççççççççççççççççççççç",
	})
	void should_reject_invalid_input(String email, String password) throws Exception {
		// When
		register(email, password)
				// Then
				.andExpect(status().isBadRequest());
	}
}
