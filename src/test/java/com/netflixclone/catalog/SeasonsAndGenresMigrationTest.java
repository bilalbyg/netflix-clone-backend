package com.netflixclone.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.netflixclone.TestcontainersConfiguration;
import java.util.List;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/** Runs the migrations a second time in a schema of its own, to compare the catalog before and after V19. */
@Tag("integration")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SeasonsAndGenresMigrationTest {

	private static final String SCHEMA = "before_seasons";

	@Autowired
	DataSource dataSource;

	@Autowired
	JdbcTemplate jdbc;

	@AfterEach
	void dropTheSchema() {
		flyway("latest").clean();
	}

	@Test
	void should_keep_the_genre_of_every_title_in_every_language() {
		// Given a catalog that still stores the genre as text on each title
		flyway("18").migrate();
		List<String> before = jdbc.queryForList(inSchema("""
				select 'movie ' || m.name || ' | ' || m.genre || ' | ' || t.locale || ' | ' || t.genre
				from {s}.movie m join {s}.movie_translation t on t.movie_id = m.id
				union all
				select 'series ' || c.name || ' | ' || c.genre || ' | ' || t.locale || ' | ' || t.genre
				from {s}.series c join {s}.series_translation t on t.series_id = c.id
				"""), String.class);

		// When
		flyway("latest").migrate();

		// Then
		List<String> after = jdbc.queryForList(inSchema("""
				select 'movie ' || m.name || ' | ' || g.name || ' | ' || t.locale || ' | ' || t.name
				from {s}.movie m join {s}.genre g on g.id = m.genre_id join {s}.genre_translation t on t.genre_id = g.id
				union all
				select 'series ' || c.name || ' | ' || g.name || ' | ' || t.locale || ' | ' || t.name
				from {s}.series c join {s}.genre g on g.id = c.genre_id join {s}.genre_translation t on t.genre_id = g.id
				"""), String.class);
		assertThat(before).hasSize(142);
		assertThat(after).containsExactlyInAnyOrderElementsOf(before);
	}

	@Test
	void should_turn_the_season_count_of_every_series_into_numbered_seasons() {
		// Given a catalog that still stores only how many seasons a series has
		flyway("18").migrate();
		List<String> before = jdbc.queryForList(
				inSchema("select name || ' ' || season_count || ' ' || season_count from {s}.series"), String.class);

		// When
		flyway("latest").migrate();

		// Then the seasons are numbered from 1 without a gap
		List<String> after = jdbc.queryForList(inSchema("""
				select c.name || ' ' || count(*) || ' ' || max(s.number)
				from {s}.series c join {s}.season s on s.series_id = c.id group by c.id, c.name
				"""), String.class);
		assertThat(before).hasSize(37);
		assertThat(after).containsExactlyInAnyOrderElementsOf(before);
	}

	private Flyway flyway(String target) {
		return Flyway.configure().dataSource(dataSource).schemas(SCHEMA).locations("classpath:db/migration")
				.target(target).cleanDisabled(false).load();
	}

	private static String inSchema(String sql) {
		return sql.replace("{s}", SCHEMA);
	}
}
