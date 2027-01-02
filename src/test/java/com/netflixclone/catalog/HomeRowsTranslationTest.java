package com.netflixclone.catalog;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.netflixclone.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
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
class HomeRowsTranslationTest {

	/** The first episode card of the seeded catalog: row 27, item 1. */
	private static final String EPISODE_ITEM = "select i.id from home_row_item i join home_row r on r.id = i.row_id "
			+ "where r.position = 27 and i.position = 1";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@BeforeEach
	void translateTheFirstRowAndOneEpisode() {
		jdbc.update("delete from home_row_translation");
		jdbc.update("delete from home_row_item_translation");
		jdbc.update("delete from movie_translation");
		jdbc.update("insert into home_row_translation (row_id, locale, title) "
				+ "select id, 'fr', 'Notre suggestion' from home_row where position = 1");
		jdbc.update("insert into movie_translation (movie_id, locale, name) "
				+ "select id, 'fr', 'Détective Néon' from movie where name = 'Neon Dedektif'");
		jdbc.update("insert into home_row_item_translation (item_id, locale, episode_title) "
				+ "select id, 'fr', 'Le premier épisode' from (" + EPISODE_ITEM + ") episode");
	}

	@Test
	void should_return_row_titles_cards_and_episode_titles_in_the_requested_language() throws Exception {
		// Given the translations above
		// When
		mvc.perform(get("/api/v1/catalog/rows").param("limit", "50").header("Accept-Language", "fr"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[0].title").value("Notre suggestion"))
				.andExpect(jsonPath("$.items[0].items[0].title").value("Détective Néon"))
				.andExpect(jsonPath("$.items[0].items[0].genre").value("Policier"))
				.andExpect(jsonPath("$.items[26].items[0].episodeTitle").value("Le premier épisode"));
	}

	@Test
	void should_keep_the_turkish_originals_for_turkish() throws Exception {
		// Given the translations above
		// When
		mvc.perform(get("/api/v1/catalog/rows").param("limit", "50").header("Accept-Language", "tr"))
				// Then
				.andExpect(jsonPath("$.items[0].title").value("Sıradaki Önerimiz"))
				.andExpect(jsonPath("$.items[0].items[0].title").value("Neon Dedektif"));
	}
}
