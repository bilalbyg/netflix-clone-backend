package com.netflixclone.catalog;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.netflixclone.TestcontainersConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
@WithMockUser(authorities = "EMAIL_VERIFIED")
class FeaturedContentTranslationTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	private void translate(String table, String owner, String name, String locale, String title, String description,
			String genre) {
		jdbc.update("delete from " + table + "_translation where locale = ? and " + table
				+ "_id = (select id from " + table + " where name = ?)", locale, name);
		jdbc.update("insert into " + table + "_translation (" + table + "_id, locale, name, description, genre) "
				+ "select id, ?, ?, ?, ? from " + owner + " where name = ?", locale, title, description, genre, name);
	}

	@Test
	void should_return_the_featured_series_in_the_requested_language() throws Exception {
		// Given
		translate("series", "series", "Caminandes", "fr", null, "Un lama curieux.", "Animation");

		// When
		mvc.perform(get("/api/v1/catalog/featured").header("Accept-Language", "fr"))
				// Then the untranslated name keeps the original
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Caminandes"))
				.andExpect(jsonPath("$.description").value("Un lama curieux."))
				.andExpect(jsonPath("$.genre").value("Animation"));
	}

	@Test
	void should_return_the_turkish_original_for_turkish_and_for_missing_translations() throws Exception {
		// Given
		jdbc.update("delete from series_translation");

		for (String language : new String[] { "tr", "en" }) {
			// When
			mvc.perform(get("/api/v1/catalog/featured").header("Accept-Language", language))
					// Then
					.andExpect(jsonPath("$.genre").value("Animasyon"));
		}
	}

	@Test
	void should_translate_the_name_and_the_general_audience_rating_of_a_movie() throws Exception {
		// Given
		jdbc.update("update movie set featured = true, maturity_rating = 'Genel' where name = 'Sintel'");
		translate("movie", "movie", "Sintel", "en", "Sintel in English", "A girl and a dragon.", "Fantasy");

		// When
		mvc.perform(get("/api/v1/catalog/featured").header("Accept-Language", "en"))
				// Then
				.andExpect(jsonPath("$.title").value("Sintel in English"))
				.andExpect(jsonPath("$.genre").value("Fantasy"))
				.andExpect(jsonPath("$.maturityRating").value("All"));
	}
}
