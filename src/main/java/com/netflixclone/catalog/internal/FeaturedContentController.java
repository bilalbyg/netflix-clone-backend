package com.netflixclone.catalog.internal;

import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/catalog")
class FeaturedContentController {

	private final MovieRepository movies;
	private final SeriesRepository series;

	FeaturedContentController(MovieRepository movies, SeriesRepository series) {
		this.movies = movies;
		this.series = series;
	}

	/** A featured movie wins over a featured series. */
	@GetMapping("/featured")
	@Transactional(readOnly = true)
	FeaturedContentResponse featured(Locale locale) {
		return movies.findFirstByFeaturedTrueOrderByCreatedAtDesc()
				.map(movie -> FeaturedContentResponse.from(movie, locale))
				.or(() -> series.findFirstByFeaturedTrueOrderByCreatedAtDesc().map(show -> FeaturedContentResponse.from(show, locale)))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No featured content"));
	}
}
