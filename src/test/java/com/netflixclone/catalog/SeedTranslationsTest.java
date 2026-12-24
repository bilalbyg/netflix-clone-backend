package com.netflixclone.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.netflixclone.TestcontainersConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@Tag("integration")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SeedTranslationsTest {

	@Autowired
	JdbcTemplate jdbc;

	@ParameterizedTest
	@ValueSource(strings = { "en", "fr" })
	void should_translate_every_seeded_text(String locale) {
		// Given the seeded catalog
		// When
		var missing = jdbc.queryForList("""
				select 'movie ' || m.name from movie m where not exists (select 1 from movie_translation t
				    where t.movie_id = m.id and t.locale = ? and t.description is not null and t.genre is not null)
				union all
				select 'series ' || s.name from series s where not exists (select 1 from series_translation t
				    where t.series_id = s.id and t.locale = ? and t.description is not null and t.genre is not null)
				union all
				select 'row ' || r.title from home_row r where not exists (select 1 from home_row_translation t
				    where t.row_id = r.id and t.locale = ?)
				union all
				select 'episode ' || i.episode_title from home_row_item i where i.episode_title is not null
				    and not exists (select 1 from home_row_item_translation t where t.item_id = i.id and t.locale = ?)
				""", String.class, locale, locale, locale, locale);

		// Then
		assertThat(missing).isEmpty();
	}
}
