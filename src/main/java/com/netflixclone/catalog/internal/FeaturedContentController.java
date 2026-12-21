package com.netflixclone.catalog.internal;

import org.springframework.http.HttpStatus;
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
	FeaturedContentResponse featured() {
		return movies.findFirstByFeaturedTrueOrderByCreatedAtDesc()
				.map(FeaturedContentResponse::from)
				.or(() -> series.findFirstByFeaturedTrueOrderByCreatedAtDesc().map(FeaturedContentResponse::from))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No featured content"));
	}
}
