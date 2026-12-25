package com.netflixclone.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.netflixclone.TestcontainersConfiguration;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@Tag("integration")
class LocalAccountTest {

	private static ResultActions signIn(MockMvc mvc) throws Exception {
		return mvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email": "admin@example.com", "password": "admin-password", "device":
						 {"deviceId": "11111111-1111-4111-8111-111111111111", "platform": "WEB", "appVersion": "1.0.0"}}
						"""));
	}

	@Nested
	@SpringBootTest
	@AutoConfigureMockMvc
	@Import(TestcontainersConfiguration.class)
	@ActiveProfiles("local")
	@Transactional
	class WithTheLocalProfile {

		@Autowired
		MockMvc mvc;

		@Autowired
		JdbcTemplate jdbc;

		@Autowired
		List<ApplicationRunner> startupTasks;

		@Test
		void should_sign_in_with_the_account_created_at_start() throws Exception {
			// Given an application that just started
			// When
			signIn(mvc)
					// Then
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.account.email").value("admin@example.com"));
		}

		@Test
		void should_keep_the_account_and_its_changed_password_on_the_next_start() throws Exception {
			// Given
			int changed = jdbc.update(
					"update account set password_hash = 'changed' where email = 'admin@example.com'");
			assertThat(changed).isEqualTo(1);

			// When
			for (ApplicationRunner task : startupTasks) {
				task.run(new DefaultApplicationArguments());
			}

			// Then
			assertThat(jdbc.queryForList(
					"select password_hash from account where email = 'admin@example.com'", String.class))
					.containsExactly("changed");
		}
	}

	@Nested
	@SpringBootTest
	@AutoConfigureMockMvc
	@Import(TestcontainersConfiguration.class)
	@Transactional
	class WithoutTheLocalProfile {

		@Autowired
		MockMvc mvc;

		@Autowired
		JdbcTemplate jdbc;

		@Test
		void should_not_have_the_account() throws Exception {
			// Given an application that just started
			// When
			signIn(mvc)
					// Then
					.andExpect(status().isUnauthorized());
			assertThat(jdbc.queryForObject(
					"select count(*) from account where email = 'admin@example.com'", Integer.class)).isZero();
		}
	}
}
