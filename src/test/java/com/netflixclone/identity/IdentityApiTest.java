package com.netflixclone.identity;

import static com.netflixclone.identity.AuthRequests.LAPTOP;
import static com.netflixclone.identity.AuthRequests.credentials;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.netflixclone.SentMails;
import com.netflixclone.TestcontainersConfiguration;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Base of tests with their own account. Not @Transactional: mails leave only after a commit. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
abstract class IdentityApiTest {

	static final String PASSWORD = "correct-horse";

	final String email = UUID.randomUUID() + "@example.com";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@Autowired
	SentMails mails;

	@AfterEach
	void deleteAccount() {
		jdbc.update("delete from account where email = ?", email);
	}

	/** The tokens of a mobile client, which are in the body. */
	record Tokens(String access, String refresh) {
	}

	Tokens register() throws Exception {
		return tokens(mvc.perform(credentials("register", email, PASSWORD, LAPTOP, "IOS"))
				.andExpect(status().isCreated()));
	}

	Tokens signIn(String password, String deviceId) throws Exception {
		return tokens(mvc.perform(credentials("login", email, password, deviceId, "IOS")).andExpect(status().isOk()));
	}

	ResultActions refresh(String refreshToken) throws Exception {
		return mvc.perform(AuthRequests.tokenInBody("refresh", refreshToken));
	}

	static Tokens tokens(ResultActions result) throws Exception {
		String body = result.andReturn().getResponse().getContentAsString();
		return new Tokens(JsonPath.read(body, "$.accessToken"), JsonPath.read(body, "$.refreshToken"));
	}

	static MockHttpServletRequestBuilder as(Tokens tokens, MockHttpServletRequestBuilder request) {
		return request.header("Authorization", "Bearer " + tokens.access());
	}

	static MockHttpServletRequestBuilder json(String path, String body) {
		return post(path).contentType(MediaType.APPLICATION_JSON).content(body);
	}

	ResultActions verify(Tokens tokens, String code) throws Exception {
		return mvc.perform(as(tokens, json("/api/v1/me/email-verification", "{\"code\": \"" + code + "\"}")));
	}

	static String otherCodeThan(String code) {
		return code.equals("000000") ? "000001" : "000000";
	}
}
