package com.netflixclone.identity;

import static com.netflixclone.identity.AuthRequests.LAPTOP;
import static com.netflixclone.identity.AuthRequests.PHONE;
import static com.netflixclone.identity.AuthRequests.atOnce;
import static com.netflixclone.identity.AuthRequests.credentials;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.netflixclone.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** One browser, two accounts: the new session replaces the cookie, so the old session has to end. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SwitchAccountApiTest {

	private static final String ADA = "ada@example.com";
	private static final String GRACE = "grace@example.com";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	private Cookie adasCookie;

	@BeforeEach
	void signInAsAda() throws Exception {
		adasCookie = open("register", ADA);
	}

	@AfterEach
	void deleteAccounts() {
		jdbc.update("delete from account where email in (?, ?)", ADA, GRACE);
	}

	private Cookie open(String action, String email, Cookie... cookies) throws Exception {
		var request = credentials(action, email, "correct-horse", LAPTOP, "WEB");
		if (cookies.length > 0) {
			request.cookie(cookies);
		}
		return mvc.perform(request).andExpect(status().is2xxSuccessful())
				.andReturn().getResponse().getCookie("refresh_token");
	}

	private List<String> accountsWithASession() {
		return jdbc.queryForList("""
				select a.email from refresh_token t join device d on d.id = t.device_id join account a on a.id = d.account_id
				order by 1
				""", String.class);
	}

	@Test
	void should_end_the_old_session_when_another_account_registers_in_the_browser() throws Exception {
		// When
		open("register", GRACE, adasCookie);

		// Then
		assertThat(accountsWithASession()).containsExactly(GRACE);
	}

	@Test
	void should_end_the_old_session_when_another_account_signs_in_in_the_browser() throws Exception {
		// Given
		open("register", GRACE);
		assertThat(accountsWithASession()).containsExactly(ADA, GRACE);

		// When
		open("login", GRACE, adasCookie);

		// Then
		assertThat(accountsWithASession()).containsExactly(GRACE);
	}

	@Test
	void should_keep_the_new_session_when_the_same_account_signs_in_again() throws Exception {
		// When
		Cookie newCookie = open("login", ADA, adasCookie);

		// Then
		mvc.perform(post("/api/v1/auth/refresh").cookie(newCookie)).andExpect(status().isOk());
	}

	@Test
	void should_not_end_anything_when_the_sign_in_or_registration_fails() throws Exception {
		// Given
		open("register", GRACE);

		// When
		mvc.perform(credentials("login", GRACE, "wrong-password", LAPTOP, "WEB").cookie(adasCookie))
				.andExpect(status().isUnauthorized());
		mvc.perform(credentials("register", GRACE, "correct-horse", PHONE, "WEB").cookie(adasCookie))
				.andExpect(status().isConflict());

		// Then
		assertThat(accountsWithASession()).containsExactly(ADA, GRACE);
	}

	@RepeatedTest(20)
	void should_not_deadlock_when_two_sign_ins_end_the_session_of_each_other() throws Exception {
		// Given
		Cookie gracesCookie = open("register", GRACE);

		// When
		List<Integer> answers = atOnce(List.of(
				() -> signInStatus(GRACE, adasCookie),
				() -> signInStatus(ADA, gracesCookie)));

		// Then
		assertThat(answers).containsOnly(200);
	}

	private int signInStatus(String email, Cookie cookie) throws Exception {
		return mvc.perform(credentials("login", email, "correct-horse", LAPTOP, "WEB").cookie(cookie))
				.andReturn().getResponse().getStatus();
	}
}
