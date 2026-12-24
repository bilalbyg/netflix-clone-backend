package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.NotNull;
import java.util.Locale;
import java.util.UUID;

record FeaturedContentResponse(@NotNull UUID id, @NotNull ContentType type, @NotNull String title,
		@NotNull String description, @NotNull String genre, @NotNull Integer releaseYear,
		@NotNull String maturityRating, Integer seasonCount, String imageUrl, @NotNull String attribution,
		@NotNull String attributionUrl) {

	static FeaturedContentResponse from(Movie movie, Locale locale) {
		return of(movie, ContentType.MOVIE, null, locale);
	}

	static FeaturedContentResponse from(Series series, Locale locale) {
		return of(series, ContentType.SERIES, series.getSeasonCount(), locale);
	}

	private static FeaturedContentResponse of(CatalogContent content, ContentType type, Integer seasonCount,
			Locale locale) {
		return new FeaturedContentResponse(content.getId(), type, content.getName(locale),
				content.getDescription(locale),
				content.getGenre(locale), content.getReleaseYear(),
				MaturityRatings.localize(content.getMaturityRating(), locale), seasonCount,
				content.getImageUrl(), content.getAttribution(), content.getAttributionUrl());
	}
}
