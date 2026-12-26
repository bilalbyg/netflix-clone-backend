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
import tools.jackson.databind.json.JsonMapper;

@Tag("integration")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CatalogPreviewsTest {

	private static final Path MANIFEST = Path.of("scripts/catalog-images/previews.json");

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void should_match_the_preview_manifest() {
		// Given
		List<String> expected = JsonMapper.builder().build().readTree(MANIFEST.toFile()).valueStream()
				.map(video -> String.join(" | ", video.get("type").asString(), video.get("title").asString(),
						"/images/catalog-previews/" + video.get("file").asString(), video.get("credit").asString()))
				.toList();

		// When
		var actual = jdbc.queryForList("""
				select concat_ws(' | ', 'movie', name, preview_url, preview_credit) from movie where preview_url is not null
				union all
				select concat_ws(' | ', 'series', name, preview_url, preview_credit) from series where preview_url is not null
				""", String.class);

		// Then
		assertThat(actual).isNotEmpty().containsExactlyInAnyOrderElementsOf(expected);
	}
}
