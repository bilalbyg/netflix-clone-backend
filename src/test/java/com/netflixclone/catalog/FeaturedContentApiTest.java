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
class FeaturedContentApiTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void should_return_the_featured_series_with_its_banner_details() throws Exception {
		// Given the seeded catalog
		// When
		mvc.perform(get("/api/v1/catalog/featured").header("Accept-Language", "tr"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.type").value("SERIES"))
				.andExpect(jsonPath("$.title").value("Caminandes"))
				.andExpect(jsonPath("$.genre").value("Animasyon"))
				.andExpect(jsonPath("$.releaseYear").value(2013))
				.andExpect(jsonPath("$.seasonCount").value(1))
				.andExpect(jsonPath("$.maturityRating").value("7+"))
				.andExpect(jsonPath("$.imageUrl").value("/images/catalog-images/caminandes.webp"))
				.andExpect(jsonPath("$.attribution").isNotEmpty());
	}

	@Test
	void should_prefer_a_featured_movie_over_a_featured_series() throws Exception {
		// Given
		jdbc.update("update movie set featured = true where name = 'Sintel'");

		// When
		mvc.perform(get("/api/v1/catalog/featured").header("Accept-Language", "tr"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.type").value("MOVIE"))
				.andExpect(jsonPath("$.title").value("Sintel"));
	}

	@Test
	void should_answer_not_found_when_nothing_is_featured() throws Exception {
		// Given
		jdbc.update("update movie set featured = false");
		jdbc.update("update series set featured = false");

		// When
		mvc.perform(get("/api/v1/catalog/featured").header("Accept-Language", "tr"))
				// Then
				.andExpect(status().isNotFound());
	}
}
