package com.netflixclone.catalog;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@WithMockUser(authorities = "EMAIL_VERIFIED")
class HomeRowsApiTest {

	@Autowired
	MockMvc mvc;

	@Test
	void should_return_the_home_rows_in_order_with_movies_and_series_mixed() throws Exception {
		// Given the seeded catalog
		// When
		mvc.perform(get("/api/v1/catalog/rows").header("Accept-Language", "tr"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(48)))
				.andExpect(jsonPath("$[0].title").value("Sıradaki Önerimiz"))
				.andExpect(jsonPath("$[5].title").value("Türkiye'de Bugünün Top 10 Dizi Listesi"))
				.andExpect(jsonPath("$[6].title").value("İzlemeye Devam Et"))
				.andExpect(jsonPath("$[6].layout").value("CONTINUE_WATCHING"))
				.andExpect(jsonPath("$[6].items[0].progressPercent").isNumber())
				.andExpect(jsonPath("$[26].layout").value("EPISODE"))
				.andExpect(jsonPath("$[26].items[0].episodeTitle").isNotEmpty())
				.andExpect(jsonPath("$[26].items[0].durationMinutes").isNumber())
				.andExpect(jsonPath("$[26].items[0].genre").isNotEmpty())
				.andExpect(jsonPath("$[47].title").value("Listem"))
				.andExpect(jsonPath("$[47].items", hasSize(1)))
				.andExpect(jsonPath("$[0].items", hasSize(10)))
				.andExpect(jsonPath("$[1].items", hasSize(10)))
				.andExpect(jsonPath("$[2].items", hasSize(10)))
				.andExpect(jsonPath("$[0].items[*].type", hasItems("MOVIE", "SERIES")))
				.andExpect(jsonPath("$[0].items[0].title").value("Neon Dedektif"))
				.andExpect(jsonPath("$[0].items[0].top10").value(true))
				.andExpect(jsonPath("$[0].items[0].badge").value("NEW"))
				.andExpect(jsonPath("$[0].layout").value("STANDARD"))
				.andExpect(jsonPath("$[3].items[*].type", everyItem(is("MOVIE"))))
				.andExpect(jsonPath("$[3].items[*].badge", hasItems("LAST_CHANCE")))
				.andExpect(jsonPath("$[5].layout").value("TOP_TEN"))
				.andExpect(jsonPath("$[5].items", hasSize(10)))
				.andExpect(jsonPath("$[5].items[*].type", everyItem(is("SERIES"))));
	}

	@Test
	void should_credit_the_images_that_require_attribution() throws Exception {
		// Given the seeded catalog
		// When
		mvc.perform(get("/api/v1/catalog/rows").header("Accept-Language", "tr"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].items[?(@.title == 'Sintel')].imageCredit",
						hasItems("© Blender Foundation, CC BY 3.0")))
				.andExpect(jsonPath("$[0].items[0].imageCredit").doesNotExist());
	}

	@Test
	void should_describe_what_the_preview_of_a_card_shows() throws Exception {
		// Given the seeded catalog
		// When
		mvc.perform(get("/api/v1/catalog/rows").header("Accept-Language", "tr"))
				// Then
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].items[?(@.title == 'Sintel')].previewUrl",
						hasItems("/images/catalog-previews/sintel.mp4")))
				.andExpect(jsonPath("$[*].items[?(@.title == 'Sintel')].previewCredit",
						hasItems("© Blender Foundation, CC BY 3.0")))
				.andExpect(jsonPath("$[*].items[?(@.title == 'Sintel')].releaseYear", hasItems(2010)))
				.andExpect(jsonPath("$[*].items[?(@.type == 'SERIES')].seasonCount", everyItem(greaterThan(0))))
				.andExpect(jsonPath("$[*].items[?(@.type == 'MOVIE')].seasonCount", everyItem(nullValue())))
				.andExpect(jsonPath("$[0].items[0].previewUrl").doesNotExist());
	}
}
