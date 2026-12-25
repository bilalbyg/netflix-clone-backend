package com.netflixclone.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.netflixclone.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class LogoutApiTest {

	private static final String LAPTOP = "11111111-1111-4111-8111-111111111111";
	private static final String PHONE = "22222222-2222-4222-8222-222222222222";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	private MockHttpServletResponse laptop;
	private MockHttpServletResponse phone;

	@BeforeEach
	void signInOnTwoDevices() throws Exception {
		laptop = open("register", LAPTOP, "WEB");
		phone = open("login", PHONE, "IOS");
	}

	private MockHttpServletResponse open(String action, String deviceId, String platform) throws Exception {
		return mvc.perform(post("/api/v1/auth/" + action)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email": "ada@example.com", "password": "correct-horse", "device":
						 {"deviceId": "%s", "platform": "%s", "appVersion": "1.0.0"}}
						""".formatted(deviceId, platform)))
				.andExpect(status().is2xxSuccessful())
				.andReturn().getResponse();
	}

	private List<String> devicesWithASession() {
		return jdbc.queryForList("""
				select d.client_device_id::text from refresh_token t join device d on d.id = t.device_id
				order by 1
				""", String.class);
	}

	@Test
	void should_end_only_the_session_of_the_cookie() throws Exception {
		// Given
		Cookie refreshToken = laptop.getCookie("refresh_token");

		// When
		mvc.perform(post("/api/v1/auth/logout").cookie(refreshToken))
				// Then
				.andExpect(status().isNoContent())
				.andExpect(content().string(""));
		assertThat(devicesWithASession()).containsExactly(PHONE);
	}

	@Test
	void should_end_only_the_session_of_the_token_in_the_body() throws Exception {
		// Given
		String refreshToken = JsonPath.read(phone.getContentAsString(), "$.refreshToken");

		// When
		mvc.perform(post("/api/v1/auth/logout")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"refreshToken\": \"" + refreshToken + "\"}"))
				// Then
				.andExpect(status().isNoContent());
		assertThat(devicesWithASession()).containsExactly(LAPTOP);
	}

	@Test
	void should_expire_the_cookie_with_the_attributes_it_was_set_with() throws Exception {
		// Given
		String whenSet = laptop.getHeader("Set-Cookie");

		// When
		String whenExpired = mvc.perform(post("/api/v1/auth/logout").cookie(laptop.getCookie("refresh_token")))
				// Then
				.andExpect(cookie().value("refresh_token", ""))
				.andExpect(cookie().maxAge("refresh_token", 0))
				.andReturn().getResponse().getHeader("Set-Cookie");
		assertThat(attributes(whenExpired)).isEqualTo(attributes(whenSet))
				.contains("Path=/api/v1/auth", "Secure", "HttpOnly", "SameSite=Strict");
	}

	/** Without the value and the lifetime, which are meant to differ. */
	private static List<String> attributes(String setCookie) {
		return Arrays.stream(setCookie.split("; "))
				.filter(part -> !part.matches("(refresh_token|Max-Age|Expires)=.*"))
				.toList();
	}

	@Test
	void should_answer_the_same_without_a_token_or_with_an_unknown_one() throws Exception {
		// When
		mvc.perform(post("/api/v1/auth/logout"))
				// Then
				.andExpect(status().isNoContent())
				.andExpect(cookie().maxAge("refresh_token", 0));

		// When
		mvc.perform(post("/api/v1/auth/logout").cookie(new Cookie("refresh_token", "unknown")))
				// Then
				.andExpect(status().isNoContent())
				.andExpect(cookie().maxAge("refresh_token", 0));

		// When
		mvc.perform(post("/api/v1/auth/logout").contentType(MediaType.APPLICATION_JSON).content("{}"))
				// Then
				.andExpect(status().isNoContent());
		assertThat(devicesWithASession()).containsExactly(LAPTOP, PHONE);
	}
}
