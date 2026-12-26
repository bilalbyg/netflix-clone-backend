package com.netflixclone.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.netflixclone.TestcontainersConfiguration;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Tag("integration")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CatalogImagesTest {

	private static final Path MANIFEST = Path.of("scripts/catalog-images/manifest.json");

	private static final String ALL_TITLES = """
			select 'movie' as type, name, image_url, image_credit from movie
			union all
			select 'series', name, image_url, image_credit from series
			""";

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void should_give_every_movie_and_series_its_own_image() {
		// Given the seeded catalog
		// When
		var urls = jdbc.query(ALL_TITLES, (row, number) -> row.getString("image_url"));

		// Then
		assertThat(urls).hasSize(71).doesNotContainNull().doesNotHaveDuplicates();
	}

	@Test
	void should_match_the_image_manifest() {
		// Given
		List<String> expected = manifest().valueStream()
				.map(image -> describe(image.get("type").asString(), image.get("title").asString(),
						"/images/catalog-images/" + image.get("file").asString()))
				.toList();

		// When
		var actual = jdbc.query(ALL_TITLES,
				(row, number) -> describe(row.getString("type"), row.getString("name"), row.getString("image_url")));

		// Then
		assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
	}

	@Test
	void should_credit_exactly_the_images_whose_license_requires_it() {
		// Given
		List<String> expected = manifest().valueStream()
				.filter(image -> image.get("license").asString().startsWith("CC BY"))
				.map(image -> image.get("title").asString())
				.toList();

		// When
		var credited = jdbc.queryForList("select name from (" + ALL_TITLES + ") t where image_credit is not null",
				String.class);

		// Then
		assertThat(credited).isNotEmpty().containsExactlyInAnyOrderElementsOf(expected);
	}

	private static JsonNode manifest() {
		return JsonMapper.builder().build().readTree(MANIFEST.toFile());
	}

	private static String describe(String type, String name, String url) {
		return type + " | " + name + " | " + url;
	}
}
