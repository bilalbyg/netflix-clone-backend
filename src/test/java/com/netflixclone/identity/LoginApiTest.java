package com.netflixclone.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.netflixclone.TestcontainersConfiguration;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class LoginApiTest {

	private static final String PHONE = "11111111-1111-4111-8111-111111111111";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	private ResultActions send(String path, String email, String password, String device) throws Exception {
		return mvc.perform(post("/api/v1/auth/" + path)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email": "%s", "password": "%s", "device": %s}
						""".formatted(email, password, device)));
	}

	private static String device(String platform) {
		return """
				{"deviceId": "%s", "platform": "%s", "appVersion": "1.0.0"}""".formatted(PHONE, platform);
	}

	private static String body(ResultActions result) throws Exception {
		return result.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
	}

	@BeforeEach
	void registerAda() throws Exception {
		send("register", "ada@example.com", "correct-horse", device("WEB")).andExpect(status().isCreated());
	}

	@Test
	void should_return_an_access_token_for_the_account_and_device() throws Exception {
		// When
		String body = body(send("login", " ADA@example.com ", "correct-horse", device("ANDROID"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.account.email").value("ada@example.com"))
				.andExpect(jsonPath("$.expiresInSeconds").value(900)));

		String accessToken = JsonPath.read(body, "$.accessToken");
		String claims = new String(Base64.getUrlDecoder().decode(accessToken.split("\\.")[1]), StandardCharsets.UTF_8);
		assertThat(JsonPath.<String>read(claims, "$.sub")).isEqualTo(JsonPath.read(body, "$.account.id"));
		assertThat(JsonPath.<String>read(claims, "$.device_id")).isEqualTo(PHONE);
	}

	@Test
	void should_give_web_the_refresh_token_only_in_a_protected_cookie() throws Exception {
		// When
		send("login", "ada@example.com", "correct-horse", device("WEB"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.refreshToken").doesNotExist())
				.andExpect(cookie().httpOnly("refresh_token", true))
				.andExpect(cookie().secure("refresh_token", true))
				.andExpect(cookie().path("refresh_token", "/api/v1/auth"))
				.andExpect(cookie().maxAge("refresh_token", 7 * 24 * 60 * 60))
				.andExpect(header().string("Set-Cookie", Matchers.containsString("SameSite=Strict")));
	}

	@Test
	void should_give_mobile_the_refresh_token_in_the_body_and_store_only_its_hash() throws Exception {
		// When
		String body = body(send("login", "ada@example.com", "correct-horse", device("IOS"))
				// Then
				.andExpect(status().isOk())
				.andExpect(cookie().doesNotExist("refresh_token")));

		String refreshToken = JsonPath.read(body, "$.refreshToken");
		String hash = HexFormat.of().formatHex(
				MessageDigest.getInstance("SHA-256").digest(refreshToken.getBytes(StandardCharsets.UTF_8)));
		assertThat(jdbc.queryForList("select token_hash from refresh_token", String.class)).containsExactly(hash);
	}

	@Test
	void should_replace_the_old_session_when_the_same_device_signs_in_again() throws Exception {
		// Given the session that registration opened on this device
		// When
		send("login", "ada@example.com", "correct-horse", device("WEB")).andExpect(status().isOk());

		// Then
		assertThat(jdbc.queryForObject("select count(*) from device", Integer.class)).isEqualTo(1);
		assertThat(jdbc.queryForObject("select count(*) from refresh_token", Integer.class)).isEqualTo(1);
	}

	@Test
	void should_answer_the_same_for_a_wrong_password_and_an_unknown_email() throws Exception {
		// When
		ResultActions wrongPassword = send("login", "ada@example.com", "wrong-password", device("WEB"));
		ResultActions unknownEmail = send("login", "nobody@example.com", "wrong-password", device("WEB"));

		// Then
		wrongPassword.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("invalid_credentials"));
		unknownEmail.andExpect(status().isUnauthorized());
		assertThat(body(unknownEmail)).isEqualTo(body(wrongPassword));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"null",
			"{\"deviceId\": \"not-a-uuid\", \"platform\": \"WEB\", \"appVersion\": \"1.0.0\"}",
			"{\"deviceId\": \"" + PHONE + "\", \"platform\": \"TOASTER\", \"appVersion\": \"1.0.0\"}",
			"{\"deviceId\": \"" + PHONE + "\", \"platform\": \"WEB\"}",
	})
	void should_reject_a_login_without_a_valid_device(String device) throws Exception {
		// When
		send("login", "ada@example.com", "correct-horse", device)
				// Then
				.andExpect(status().isBadRequest());
	}

	@Test
	void should_refuse_every_login_after_five_wrong_passwords() throws Exception {
		// Given an account of its own, because the attempts are kept in memory and outlive the test
		send("register", "locked-out@example.com", "correct-horse", device("WEB")).andExpect(status().isCreated());
		for (String email : new String[] {"locked-out@example.com", "LOCKED-OUT@example.com", " locked-out@example.com",
				"Locked-Out@Example.com", "locked-out@example.com "}) {
			send("login", email, "wrong-password", device("WEB")).andExpect(status().isUnauthorized());
		}

		// When even the correct password arrives
		send("login", "locked-out@example.com", "correct-horse", device("WEB"))
				// Then
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("too_many_attempts"));
	}

	@Test
	void should_count_from_zero_again_after_a_successful_login() throws Exception {
		// Given
		send("register", "alan@example.com", "correct-horse", device("WEB")).andExpect(status().isCreated());
		for (int i = 0; i < 4; i++) {
			send("login", "alan@example.com", "wrong-password", device("WEB")).andExpect(status().isUnauthorized());
		}
		send("login", "alan@example.com", "correct-horse", device("WEB")).andExpect(status().isOk());

		// When
		send("login", "alan@example.com", "wrong-password", device("WEB"))
				// Then
				.andExpect(status().isUnauthorized());
		send("login", "alan@example.com", "correct-horse", device("WEB")).andExpect(status().isOk());
	}
}
