package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record FeaturedContentResponse(@NotNull UUID id, @NotNull ContentType type, @NotNull String title,
		@NotNull String description, @NotNull String genre, @NotNull Integer releaseYear,
		@NotNull String maturityRating, Integer seasonCount, String imageUrl, @NotNull String attribution,
		@NotNull String attributionUrl) {

	static FeaturedContentResponse from(Movie movie) {
		return of(movie, ContentType.MOVIE, null);
	}

	static FeaturedContentResponse from(Series series) {
		return of(series, ContentType.SERIES, series.getSeasonCount());
	}

	private static FeaturedContentResponse of(CatalogContent content, ContentType type, Integer seasonCount) {
		return new FeaturedContentResponse(content.getId(), type, content.getName(), content.getDescription(),
				content.getGenre(), content.getReleaseYear(), content.getMaturityRating(), seasonCount,
				content.getImageUrl(), content.getAttribution(), content.getAttributionUrl());
	}
}
