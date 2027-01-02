package com.netflixclone.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.netflixclone.TestcontainersConfiguration;
import java.util.ArrayList;
import java.util.List;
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
class CatalogListApiTest {

	private static final String MOVIES = "/api/v1/catalog/movies";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@ParameterizedTest
	@ValueSource(strings = { "movie", "series" })
	void should_return_every_title_once_and_newest_first_across_pages(String table) throws Exception {
		// Given titles of which some were created at the same moment
		jdbc.update("update " + table + " set created_at = '2026-01-01T00:00:00.123456Z'");
		jdbc.update("update " + table + " set created_at = '2026-02-01T00:00:00Z' where name < 'D'");
		List<String> expected = jdbc.queryForList(
				"select id::text from " + table + " order by created_at desc, id desc", String.class);

		// When
		List<String> ids = new ArrayList<>();
		String path = "/api/v1/catalog/" + (table.equals("movie") ? "movies" : "series");
		String cursor = null;
		do {
			String page = page(path, 7, cursor);
			ids.addAll(JsonPath.read(page, "$.items[*].id"));
			cursor = JsonPath.read(page, "$.nextCursor");
		} while (cursor != null && ids.size() <= expected.size());

		// Then
		assertThat(ids).containsExactlyElementsOf(expected);
	}

	@Test
	void should_not_repeat_a_title_when_a_newer_one_is_added_between_two_pages() throws Exception {
		// Given the first page was read
		String first = page(MOVIES, 5, null);
		List<String> seen = JsonPath.read(first, "$.items[*].id");

		// When a newer movie arrives before the second page is read
		jdbc.update("""
				insert into movie (name, description, attribution, attribution_url, release_year, maturity_rating, genre_id, created_at)
				select 'Yeni', 'Yeni', 'Yeni', '#', 2026, '7+', id, now() + interval '1 day' from genre limit 1
				""");
		List<String> second = JsonPath.read(page(MOVIES, 5, JsonPath.read(first, "$.nextCursor")), "$.items[*].id");

		// Then
		assertThat(second).hasSize(5).doesNotContainAnyElementsOf(seen);
	}

	@Test
	void should_not_offer_another_page_when_the_last_one_is_exactly_full() throws Exception {
		// Given
		int movies = jdbc.queryForObject("select count(*) from movie", Integer.class);

		// When
		mvc.perform(get(MOVIES).param("limit", String.valueOf(movies)))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(movies)))
				.andExpect(jsonPath("$.nextCursor").isEmpty());
	}

	@Test
	void should_return_an_empty_page_when_there_are_no_movies() throws Exception {
		// Given
		jdbc.update("delete from home_row_item");
		jdbc.update("delete from movie");

		// When
		mvc.perform(get(MOVIES))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(0)))
				.andExpect(jsonPath("$.nextCursor").isEmpty());
	}

	@Test
	void should_return_twenty_titles_in_the_requested_language_by_default() throws Exception {
		// Given Sintel is the newest movie
		jdbc.update("update movie set created_at = now() + interval '1 day' where name = 'Sintel'");

		// When
		mvc.perform(get(MOVIES).header("Accept-Language", "fr"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(20)))
				.andExpect(jsonPath("$.nextCursor").isNotEmpty())
				.andExpect(jsonPath("$.items[0].title").value("Sintel"))
				.andExpect(jsonPath("$.items[0].genre").value("Fantastique"))
				.andExpect(jsonPath("$.items[0].releaseYear").value(2010))
				.andExpect(jsonPath("$.items[0].imageCredit").value("© Blender Foundation, CC BY 3.0"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "not a cursor", "YWJj", "MjAyNi0wMS0wMVQwMDowMDowMFp8YWJj", "%%%",
			"KzkwMDAwMDAwMC0wMS0wMVQwMDowMDowMFp8MDAwMDAwMDAtMDAwMC0wMDAwLTAwMDAtMDAwMDAwMDAwMDAw" })
	void should_reject_a_cursor_it_did_not_create(String cursor) throws Exception {
		// When
		mvc.perform(get(MOVIES).param("cursor", cursor))
				// Then
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("invalid_cursor"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "-1", "51", "many" })
	void should_reject_a_page_size_outside_the_limits(String limit) throws Exception {
		// When
		mvc.perform(get(MOVIES).param("limit", limit))
				// Then
				.andExpect(status().isBadRequest());
	}

	private String page(String path, int limit, String cursor) throws Exception {
		var request = get(path).param("limit", String.valueOf(limit));
		if (cursor != null) {
			request.param("cursor", cursor);
		}
		return mvc.perform(request).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
	}
}
