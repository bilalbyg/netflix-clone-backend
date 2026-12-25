package com.netflixclone.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.netflixclone.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.RepeatedTest;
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
import org.springframework.test.web.servlet.ResultActions;

/** Not transactional on purpose: a test transaction would hide a rollback and block the other threads. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RefreshApiTest {

	private static final String LAPTOP = "11111111-1111-4111-8111-111111111111";
	private static final String PHONE = "22222222-2222-4222-8222-222222222222";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@AfterEach
	void deleteAda() {
		jdbc.update("delete from account where email = 'ada@example.com'");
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

	private String openOnPhone(String action) throws Exception {
		return tokenIn(open(action, PHONE, "IOS"));
	}

	private static String tokenIn(MockHttpServletResponse response) throws Exception {
		return JsonPath.read(response.getContentAsString(), "$.refreshToken");
	}

	private ResultActions sendInBody(String action, String refreshToken) throws Exception {
		return mvc.perform(post("/api/v1/auth/" + action)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"refreshToken\": \"" + refreshToken + "\"}"));
	}

	private int rows() {
		return jdbc.queryForObject("select count(*) from refresh_token", Integer.class);
	}

	private int usableTokens() {
		return jdbc.queryForObject(
				"select count(*) from refresh_token where used_at is null and expires_at > now()", Integer.class);
	}

	private void letTheGracePeriodPass() {
		jdbc.update("update refresh_token set used_at = used_at - interval '21 seconds'");
	}

	@Test
	void should_give_web_a_new_access_token_and_a_new_cookie() throws Exception {
		// Given
		MockHttpServletResponse signedIn = open("register", LAPTOP, "WEB");
		Cookie oldCookie = signedIn.getCookie("refresh_token");

		// When
		MockHttpServletResponse refreshed = mvc.perform(post("/api/v1/auth/refresh").cookie(oldCookie))
				// Then
				.andExpect(status().isOk())
				.andExpect(header().string("Cache-Control", "no-store"))
				.andExpect(jsonPath("$.account.email").value("ada@example.com"))
				.andExpect(jsonPath("$.expiresInSeconds").value(900))
				.andExpect(jsonPath("$.refreshToken").doesNotExist())
				.andExpect(cookie().httpOnly("refresh_token", true))
				.andExpect(cookie().secure("refresh_token", true))
				.andExpect(cookie().path("refresh_token", "/api/v1/auth"))
				.andExpect(cookie().maxAge("refresh_token", 7 * 24 * 60 * 60))
				.andReturn().getResponse();
		assertThat(refreshed.getCookie("refresh_token").getValue()).isNotEqualTo(oldCookie.getValue());
		String accessToken = JsonPath.read(refreshed.getContentAsString(), "$.accessToken");
		String claims = new String(Base64.getUrlDecoder().decode(accessToken.split("\\.")[1]), StandardCharsets.UTF_8);
		assertThat(JsonPath.<String>read(claims, "$.sub"))
				.isEqualTo(JsonPath.read(signedIn.getContentAsString(), "$.account.id"));
		assertThat(JsonPath.<String>read(claims, "$.device_id")).isEqualTo(LAPTOP);

		// When
		mvc.perform(post("/api/v1/auth/refresh").cookie(refreshed.getCookie("refresh_token")))
				// Then
				.andExpect(status().isOk());
	}

	@Test
	void should_give_mobile_the_new_token_in_the_body_for_another_seven_days() throws Exception {
		// Given
		String oldToken = openOnPhone("register");
		jdbc.update("update refresh_token set expires_at = now() + interval '1 minute'");

		// When
		String newToken = tokenIn(sendInBody("refresh", oldToken)
				// Then
				.andExpect(status().isOk())
				.andExpect(cookie().doesNotExist("refresh_token"))
				.andReturn().getResponse());
		assertThat(newToken).isNotBlank().isNotEqualTo(oldToken);
		assertThat(jdbc.queryForObject("select expires_at from refresh_token where used_at is null", OffsetDateTime.class))
				.isAfter(OffsetDateTime.now().plusDays(7).minusMinutes(5));
	}

	@Test
	void should_end_only_the_session_of_the_device_when_a_used_token_comes_back() throws Exception {
		// Given
		Cookie stolen = open("register", LAPTOP, "WEB").getCookie("refresh_token");
		String phoneToken = openOnPhone("login");
		Cookie newest = mvc.perform(post("/api/v1/auth/refresh").cookie(stolen))
				.andExpect(status().isOk())
				.andReturn().getResponse().getCookie("refresh_token");
		letTheGracePeriodPass();

		// When
		mvc.perform(post("/api/v1/auth/refresh").cookie(stolen))
				// Then
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("invalid_refresh_token"))
				.andExpect(cookie().maxAge("refresh_token", 0));
		mvc.perform(post("/api/v1/auth/refresh").cookie(newest)).andExpect(status().isUnauthorized());
		sendInBody("refresh", phoneToken).andExpect(status().isOk());
	}

	@Test
	void should_answer_the_same_for_a_missing_unknown_expired_or_used_token() throws Exception {
		// Given
		String expired = openOnPhone("register");
		jdbc.update("update refresh_token set expires_at = now() - interval '1 second'");
		String used = tokenIn(open("login", LAPTOP, "ANDROID"));
		sendInBody("refresh", used).andExpect(status().isOk());
		letTheGracePeriodPass();

		// When
		String missing = refused(mvc.perform(post("/api/v1/auth/refresh")));

		// Then
		assertThat(missing).contains("\"invalid_refresh_token\"");
		assertThat(refused(sendInBody("refresh", "unknown"))).isEqualTo(missing);
		assertThat(refused(sendInBody("refresh", expired))).isEqualTo(missing);
		assertThat(refused(sendInBody("refresh", used))).isEqualTo(missing);
	}

	private static String refused(ResultActions result) throws Exception {
		return result.andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
	}

	@Test
	void should_expire_the_cookie_of_an_unknown_token() throws Exception {
		// When
		mvc.perform(post("/api/v1/auth/refresh").cookie(new Cookie("refresh_token", "unknown")))
				// Then
				.andExpect(status().isUnauthorized())
				.andExpect(cookie().value("refresh_token", ""))
				.andExpect(cookie().path("refresh_token", "/api/v1/auth"))
				.andExpect(cookie().maxAge("refresh_token", 0));
	}

	@Test
	void should_end_the_whole_session_on_logout_even_with_a_used_token() throws Exception {
		// Given
		String first = openOnPhone("register");
		String second = tokenIn(sendInBody("refresh", first).andReturn().getResponse());

		// When
		sendInBody("logout", second).andExpect(status().isNoContent());

		// Then
		assertThat(rows()).isZero();

		// Given
		String used = openOnPhone("login");
		sendInBody("refresh", used).andExpect(status().isOk());

		// When
		sendInBody("logout", used).andExpect(status().isNoContent());

		// Then
		assertThat(rows()).isZero();
	}

	@RepeatedTest(10)
	void should_leave_one_usable_token_when_a_token_arrives_many_times_at_once() throws Exception {
		// Given
		String token = openOnPhone("register");
		List<String> newTokens = Collections.synchronizedList(new ArrayList<>());
		Callable<Integer> refresh = () -> {
			ResultActions result = sendInBody("refresh", token);
			newTokens.add(tokenIn(result.andReturn().getResponse()));
			return statusOf(result);
		};

		// When
		List<Integer> answers = atOnce(List.of(refresh, refresh, refresh, refresh, refresh, refresh));

		// Then every request is within the grace period, and each one withdrew the token of the one before
		assertThat(answers).containsOnly(200);
		assertThat(newTokens).doesNotHaveDuplicates();
		assertThat(usableTokens()).isEqualTo(1);
		String usableHash = jdbc.queryForObject("select token_hash from refresh_token where used_at is null", String.class);
		List<String> usable = newTokens.stream().filter(newToken -> sha256(newToken).equals(usableHash)).toList();
		assertThat(usable).hasSize(1);
		sendInBody("refresh", usable.getFirst()).andExpect(status().isOk());
	}

	private static String sha256(String token) {
		try {
			return HexFormat.of().formatHex(
					MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
		}
		catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	@RepeatedTest(10)
	void should_leave_no_usable_token_when_logout_meets_refresh() throws Exception {
		// Given
		String token = openOnPhone("register");

		// When
		List<Integer> answers = atOnce(List.of(
				() -> statusOf(sendInBody("refresh", token)),
				() -> statusOf(sendInBody("logout", token))));

		// Then
		assertThat(answers.get(0)).isIn(200, 401);
		assertThat(answers.get(1)).isEqualTo(204);
		assertThat(rows()).isZero();
	}

	@RepeatedTest(10)
	void should_keep_only_the_new_login_when_it_meets_refresh() throws Exception {
		// Given
		String token = openOnPhone("register");
		List<String> newLogin = new ArrayList<>();

		// When
		List<Integer> answers = atOnce(List.of(
				() -> statusOf(sendInBody("refresh", token)),
				() -> {
					newLogin.add(openOnPhone("login"));
					return 200;
				}));

		// Then
		assertThat(answers.get(0)).isIn(200, 401);
		assertThat(rows()).isEqualTo(1);
		sendInBody("refresh", newLogin.getFirst()).andExpect(status().isOk());
	}

	private static int statusOf(ResultActions result) {
		return result.andReturn().getResponse().getStatus();
	}

	/** Runs every task in its own thread and lets them all go at the same moment. */
	private static List<Integer> atOnce(List<Callable<Integer>> tasks) throws Exception {
		CountDownLatch ready = new CountDownLatch(tasks.size());
		CountDownLatch go = new CountDownLatch(1);
		try (ExecutorService threads = Executors.newFixedThreadPool(tasks.size())) {
			List<Future<Integer>> results = new ArrayList<>();
			for (Callable<Integer> task : tasks) {
				results.add(threads.submit(() -> {
					ready.countDown();
					go.await();
					return task.call();
				}));
			}
			ready.await();
			go.countDown();
			List<Integer> answers = new ArrayList<>();
			for (Future<Integer> result : results) {
				answers.add(result.get(30, TimeUnit.SECONDS));
			}
			return answers;
		}
	}
}
