package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.NotNull;
import java.util.Locale;
import java.util.UUID;

record MovieDetailResponse(@NotNull UUID id, @NotNull String title, @NotNull String description,
		@NotNull String genre, @NotNull Integer releaseYear, @NotNull String maturityRating, String imageUrl,
		String imageCredit, String previewUrl, String previewCredit, @NotNull String attribution,
		@NotNull String attributionUrl) {

	static MovieDetailResponse from(Movie movie, Locale locale) {
		return new MovieDetailResponse(movie.getId(), movie.getName(locale), movie.getDescription(locale),
				movie.getGenre(locale), movie.getReleaseYear(),
				MaturityRatings.localize(movie.getMaturityRating(), locale), movie.getImageUrl(),
				movie.getImageCredit(), movie.getPreviewUrl(), movie.getPreviewCredit(), movie.getAttribution(),
				movie.getAttributionUrl());
	}
}
