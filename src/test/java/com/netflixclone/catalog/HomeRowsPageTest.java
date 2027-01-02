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
class HomeRowsPageTest {

	private static final String ROWS = "/api/v1/catalog/rows";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void should_return_every_row_once_and_in_order_across_pages() throws Exception {
		// Given positions with a gap
		jdbc.update("update home_row set position = position + 100 where position > 20");
		List<String> expected = jdbc.queryForList("select id::text from home_row order by position", String.class);

		// When
		List<String> ids = new ArrayList<>();
		String cursor = null;
		do {
			var request = get(ROWS).param("limit", "7");
			if (cursor != null) {
				request.param("cursor", cursor);
			}
			String page = mvc.perform(request).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
			ids.addAll(JsonPath.read(page, "$.items[*].id"));
			cursor = JsonPath.read(page, "$.nextCursor");
		} while (cursor != null && ids.size() <= expected.size());

		// Then
		assertThat(ids).hasSize(48).containsExactlyElementsOf(expected);
	}

	@Test
	void should_return_ten_rows_by_default() throws Exception {
		// When
		mvc.perform(get(ROWS))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(10)))
				.andExpect(jsonPath("$.nextCursor").isNotEmpty());
	}

	@Test
	void should_not_offer_another_page_when_the_last_one_is_exactly_full() throws Exception {
		// Given the 48 seeded rows
		// When
		mvc.perform(get(ROWS).param("limit", "48"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(48)))
				.andExpect(jsonPath("$.nextCursor").isEmpty());
	}

	@Test
	void should_return_an_empty_page_when_there_are_no_rows() throws Exception {
		// Given
		jdbc.update("delete from home_row_item");
		jdbc.update("delete from home_row");

		// When
		mvc.perform(get(ROWS))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(0)))
				.andExpect(jsonPath("$.nextCursor").isEmpty());
	}

	/** Empty, plain text, "abc" in Base64, and a number that does not fit into a position. */
	@ParameterizedTest
	@ValueSource(strings = { "", "not a cursor", "YWJj", "OTk5OTk5OTk5OTk5" })
	void should_reject_a_cursor_it_did_not_create(String cursor) throws Exception {
		// When
		mvc.perform(get(ROWS).param("cursor", cursor))
				// Then
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("invalid_cursor"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "51" })
	void should_reject_a_page_size_outside_the_limits(String limit) throws Exception {
		// When
		mvc.perform(get(ROWS).param("limit", limit))
				// Then
				.andExpect(status().isBadRequest());
	}
}
