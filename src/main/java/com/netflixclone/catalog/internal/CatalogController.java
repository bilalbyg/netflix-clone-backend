package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Lists and details of films and series. */
@RestController
@RequestMapping("/api/v1/catalog")
class CatalogController {

	private static final String DEFAULT_LIMIT = "20";

	private static final int MAX_LIMIT = 50;

	private final MovieRepository movies;
	private final SeriesRepository series;

	CatalogController(MovieRepository movies, SeriesRepository series) {
		this.movies = movies;
		this.series = series;
	}

	@GetMapping("/movies")
	@Transactional(readOnly = true)
	CatalogPageResponse listMovies(@RequestParam(required = false) String cursor,
			@RequestParam(defaultValue = DEFAULT_LIMIT) @Min(1) @Max(MAX_LIMIT) int limit, Locale locale) {
		return page(movies, cursor, limit, locale);
	}

	@GetMapping("/series")
	@Transactional(readOnly = true)
	CatalogPageResponse listSeries(@RequestParam(required = false) String cursor,
			@RequestParam(defaultValue = DEFAULT_LIMIT) @Min(1) @Max(MAX_LIMIT) int limit, Locale locale) {
		return page(series, cursor, limit, locale);
	}

	@GetMapping("/movies/{id}")
	@Transactional(readOnly = true)
	MovieDetailResponse movie(@PathVariable UUID id, Locale locale) {
		return movies.findById(id).map(movie -> MovieDetailResponse.from(movie, locale))
				.orElseThrow(ContentNotFoundException::new);
	}

	@GetMapping("/series/{id}")
	@Transactional(readOnly = true)
	SeriesDetailResponse series(@PathVariable UUID id, Locale locale) {
		return series.findById(id).map(show -> SeriesDetailResponse.from(show, locale))
				.orElseThrow(ContentNotFoundException::new);
	}

	private static CatalogPageResponse page(CatalogContentRepository<?> titles, String cursor, int limit, Locale locale) {
		Limit oneMore = Limit.of(limit + 1);
		List<? extends CatalogContent> found;
		if (cursor == null) {
			found = titles.findByOrderByCreatedAtDescIdDesc(oneMore);
		}
		else {
			CatalogCursor after = CatalogCursor.decode(cursor);
			found = titles.findAfter(after.createdAt(), after.id(), oneMore);
		}
		return CatalogPageResponse.from(found, limit, locale);
	}
}
