package com.netflixclone.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.netflixclone.TestcontainersConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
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
class SeasonsAndEpisodesTest {

	private static final String ADD_SEASON = "insert into season (series_id, number) "
			+ "select id, ? from series where name = 'Caminandes'";

	private static final String ADD_EPISODE = "insert into episode (season_id, number, name, description, duration_seconds) "
			+ "select s.id, ?, 'Test', 'Test', 60 from season s join series c on c.id = s.series_id "
			+ "where c.name = 'Caminandes' and s.number = 1";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void should_seed_the_three_caminandes_films_as_episodes() {
		// Given the seeded catalog
		// When
		var episodes = jdbc.queryForList("""
				select s.number || '.' || e.number || ' ' || e.name || ' ' || e.duration_seconds
				from episode e join season s on s.id = e.season_id join series c on c.id = s.series_id
				where c.name = 'Caminandes' order by s.number, e.number
				""", String.class);

		// Then
		assertThat(episodes).containsExactly("1.1 Llama Drama 90", "1.2 Gran Dillama 146", "1.3 Llamigos 150");
	}

	@Test
	void should_count_the_seasons_of_a_series() throws Exception {
		// Given the featured series, seeded with one season
		jdbc.update(ADD_SEASON, 2);

		// When
		mvc.perform(get("/api/v1/catalog/featured"))
				// Then
				.andExpect(jsonPath("$.title").value("Caminandes"))
				.andExpect(jsonPath("$.seasonCount").value(2));
	}

	@Test
	void should_reject_a_second_season_with_the_same_number() {
		// Given season 1 exists
		// When / Then
		assertThatThrownBy(() -> jdbc.update(ADD_SEASON, 1)).isInstanceOf(DuplicateKeyException.class);
	}

	@Test
	void should_reject_a_second_episode_with_the_same_number_in_a_season() {
		// Given episode 1 exists
		// When / Then
		assertThatThrownBy(() -> jdbc.update(ADD_EPISODE, 1)).isInstanceOf(DuplicateKeyException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = { ADD_SEASON, ADD_EPISODE })
	void should_reject_numbers_below_one(String insert) {
		// When / Then
		assertThatThrownBy(() -> jdbc.update(insert, 0)).isInstanceOf(DataIntegrityViolationException.class)
				.isNotInstanceOf(DuplicateKeyException.class);
	}
}
