package com.netflixclone.identity;

import static com.netflixclone.identity.AuthRequests.LAPTOP;
import static com.netflixclone.identity.AuthRequests.atOnce;
import static com.netflixclone.identity.AuthRequests.credentials;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.netflixclone.TestcontainersConfiguration;
import java.util.List;
import java.util.concurrent.Callable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** Not transactional on purpose: a test transaction would hide what the request itself commits. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RegisterTransactionTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@AfterEach
	void deleteAda() {
		jdbc.execute("alter table refresh_token drop constraint if exists no_new_session");
		jdbc.update("delete from account where email = 'ada@example.com'");
	}

	private int register() throws Exception {
		return mvc.perform(credentials("register", "ada@example.com", "correct-horse", LAPTOP, "WEB"))
				.andReturn().getResponse().getStatus();
	}

	private int accounts() {
		return jdbc.queryForObject("select count(*) from account where email = 'ada@example.com'", Integer.class);
	}

	@Test
	void should_leave_no_account_behind_when_the_session_cannot_start() throws Exception {
		// Given a database that refuses every new refresh token
		jdbc.execute("alter table refresh_token add constraint no_new_session check (false) not valid");

		// When
		assertThatThrownBy(this::register).hasStackTraceContaining("no_new_session");

		// Then
		assertThat(accounts()).isZero();

		// When the same user tries again
		jdbc.execute("alter table refresh_token drop constraint no_new_session");

		// Then
		assertThat(register()).isEqualTo(201);
	}

	@RepeatedTest(10)
	void should_create_one_account_when_the_same_email_registers_twice_at_once() throws Exception {
		// Given
		Callable<Integer> register = this::register;

		// When
		List<Integer> answers = atOnce(List.of(register, register));

		// Then
		assertThat(answers).containsExactlyInAnyOrder(201, 409);
		assertThat(accounts()).isEqualTo(1);
		assertThat(jdbc.queryForObject("select count(*) from refresh_token", Integer.class)).isEqualTo(1);
	}
}
