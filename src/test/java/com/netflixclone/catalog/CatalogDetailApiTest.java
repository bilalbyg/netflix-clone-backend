package com.netflixclone.catalog;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.netflixclone.TestcontainersConfiguration;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
class CatalogDetailApiTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void should_return_a_movie_with_its_attribution() throws Exception {
		// Given
		UUID sintel = jdbc.queryForObject("select id from movie where name = 'Sintel'", UUID.class);

		// When
		mvc.perform(get("/api/v1/catalog/movies/{id}", sintel).header("Accept-Language", "en"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(sintel.toString()))
				.andExpect(jsonPath("$.title").value("Sintel"))
				.andExpect(jsonPath("$.description").isNotEmpty())
				.andExpect(jsonPath("$.genre").value("Fantasy"))
				.andExpect(jsonPath("$.releaseYear").value(2010))
				.andExpect(jsonPath("$.attribution").value(containsString("CC BY 3.0")))
				.andExpect(jsonPath("$.attributionUrl").value("https://durian.blender.org"))
				.andExpect(jsonPath("$.previewCredit").value("© Blender Foundation, CC BY 3.0"));
	}

	@Test
	void should_return_a_series_with_its_seasons_and_episodes_in_order() throws Exception {
		// Given a second season that was added before a new first episode
		jdbc.update("insert into season (series_id, number) select id, 2 from series where name = 'Caminandes'");
		jdbc.update("update episode set number = 9 where name = 'Llama Drama'");

		// When
		mvc.perform(get("/api/v1/catalog/series/{id}", caminandes()).header("Accept-Language", "fr"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Caminandes"))
				.andExpect(jsonPath("$.attribution").value(containsString("CC BY 3.0")))
				.andExpect(jsonPath("$.seasons[*].number", contains(1, 2)))
				.andExpect(jsonPath("$.seasons[0].episodes[*].title", contains("Gran Dillama", "Llamigos", "Llama Drama")))
				.andExpect(jsonPath("$.seasons[0].episodes[*].number", contains(2, 3, 9)))
				.andExpect(jsonPath("$.seasons[0].episodes[0].durationSeconds").value(146))
				.andExpect(jsonPath("$.seasons[0].episodes[0].description").value(containsString("clôture")))
				.andExpect(jsonPath("$.seasons[1].episodes", hasSize(0)));
	}

	@ParameterizedTest
	@ValueSource(strings = { "movies", "series" })
	void should_answer_not_found_for_an_unknown_title(String type) throws Exception {
		// When
		mvc.perform(get("/api/v1/catalog/" + type + "/{id}", UUID.randomUUID()))
				// Then
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("content_not_found"));
	}

	@Test
	void should_not_find_a_series_among_the_movies() throws Exception {
		// When
		mvc.perform(get("/api/v1/catalog/movies/{id}", caminandes()))
				// Then
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("content_not_found"));
	}

	private UUID caminandes() {
		return jdbc.queryForObject("select id from series where name = 'Caminandes'", UUID.class);
	}
}
