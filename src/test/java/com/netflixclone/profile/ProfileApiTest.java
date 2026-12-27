package com.netflixclone.profile;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.netflixclone.TestcontainersConfiguration;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Base of tests that act as an account of their own. The profile module only knows its id, so no account is stored. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
abstract class ProfileApiTest {

	static final String PATH = "/api/v1/profiles";

	final UUID accountId = UUID.randomUUID();

	@Autowired
	MockMvc mvc;

	static MockHttpServletRequestBuilder list(UUID accountId) {
		return get(PATH).with(verified(accountId));
	}

	static MockHttpServletRequestBuilder create(UUID accountId, String body) {
		return post(PATH).with(verified(accountId)).contentType(MediaType.APPLICATION_JSON).content(body);
	}

	static String body(String name) {
		return body(name, false, "CLASSIC");
	}

	static String body(String name, boolean isKids, String avatar) {
		return "{\"name\": \"%s\", \"isKids\": %s, \"avatar\": \"%s\"}".formatted(name, isKids, avatar);
	}

	private static RequestPostProcessor verified(UUID accountId) {
		return jwt().jwt(token -> token.subject(accountId.toString()))
				.authorities(new SimpleGrantedAuthority("EMAIL_VERIFIED"));
	}
}
