package com.netflixclone.identity;

import static com.netflixclone.identity.AuthRequests.PHONE;
import static com.netflixclone.identity.AuthRequests.credentials;
import static com.netflixclone.identity.AuthRequests.tokenIn;
import static com.netflixclone.identity.AuthRequests.tokenInBody;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.netflixclone.TestcontainersConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** A client that never received the answer of a refresh can only send its old token again. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class LostRefreshAnswerTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	private String first;

	@BeforeEach
	void registerAda() throws Exception {
		first = tokenIn(mvc.perform(credentials("register", "ada@example.com", "correct-horse", PHONE, "IOS"))
				.andExpect(status().isCreated()));
	}

	@AfterEach
	void deleteAda() {
		jdbc.update("delete from account where email = 'ada@example.com'");
	}

	private String refresh(String token) throws Exception {
		return tokenIn(mvc.perform(tokenInBody("refresh", token)).andExpect(status().isOk()));
	}

	private void refuse(String token) throws Exception {
		mvc.perform(tokenInBody("refresh", token)).andExpect(status().isUnauthorized());
	}

	private int usableTokens() {
		return jdbc.queryForObject(
				"select count(*) from refresh_token where used_at is null and expires_at > now()", Integer.class);
	}

	@Test
	void should_give_another_token_when_the_first_answer_was_lost() throws Exception {
		// Given an answer that never arrived
		String lost = refresh(first);

		// When
		String second = refresh(first);

		// Then
		assertThat(second).isNotEqualTo(lost);
		assertThat(usableTokens()).isEqualTo(1);
		refresh(second);
	}

	@Test
	void should_accept_the_old_token_again_when_the_second_answer_was_lost_too() throws Exception {
		// Given
		refresh(first);
		refresh(first);

		// When
		String third = refresh(first);

		// Then
		assertThat(usableTokens()).isEqualTo(1);
		refresh(third);
	}

	@Test
	void should_end_the_session_when_the_old_token_comes_back_after_the_grace_period() throws Exception {
		// Given
		String second = refresh(first);
		jdbc.update("update refresh_token set used_at = used_at - interval '21 seconds'");

		// When
		refuse(first);

		// Then
		assertThat(usableTokens()).isZero();
		refuse(second);
	}

	@Test
	void should_end_the_session_when_the_replacement_was_already_used() throws Exception {
		// Given a second token that did arrive, because the client used it
		String third = refresh(refresh(first));

		// When
		refuse(first);

		// Then
		assertThat(usableTokens()).isZero();
		refuse(third);
	}

	@Test
	void should_end_the_session_when_a_withdrawn_token_is_used_after_all() throws Exception {
		// Given two parties that both swapped the first token
		String withdrawn = refresh(first);
		String newest = refresh(first);

		// When
		refuse(withdrawn);

		// Then
		assertThat(usableTokens()).isZero();
		refuse(newest);
	}

	@Test
	void should_not_accept_the_old_token_after_a_logout() throws Exception {
		// Given
		refresh(first);
		mvc.perform(tokenInBody("logout", first)).andExpect(status().isNoContent());

		// When
		refuse(first);

		// Then
		assertThat(usableTokens()).isZero();
	}
}
