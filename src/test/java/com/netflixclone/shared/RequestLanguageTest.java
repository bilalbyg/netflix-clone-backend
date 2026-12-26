package com.netflixclone.shared;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = RequestLanguageTest.LanguageProbe.class)
@Import(RequestLanguageTest.LanguageProbe.class)
@WithMockUser(authorities = "EMAIL_VERIFIED")
class RequestLanguageTest {

	/** Answers with the language a controller would see. */
	@RestController
	static class LanguageProbe {
		@GetMapping("/api/v1/probe")
		String language(Locale locale) {
			return locale.getLanguage();
		}
	}

	@Autowired
	MockMvc mvc;

	@ParameterizedTest
	@CsvSource(delimiter = '|', value = { "tr | tr", "en-US | en", "fr-CA | fr", "de-DE | en", "de, fr;q=0.8 | fr" })
	void should_pick_a_supported_language_from_the_accept_language_header(String accepted, String expected)
			throws Exception {
		// Given / When
		mvc.perform(get("/api/v1/probe").header("Accept-Language", accepted))
				// Then
				.andExpect(content().string(expected))
				.andExpect(header().string("Content-Language", expected))
				.andExpect(header().stringValues("Vary", org.hamcrest.Matchers.hasItem("Accept-Language")));
	}

	@Test
	void should_use_english_when_no_language_is_asked_for() throws Exception {
		// Given / When
		mvc.perform(get("/api/v1/probe"))
				// Then
				.andExpect(content().string("en"))
				.andExpect(header().string("Content-Language", "en"));
	}
}
