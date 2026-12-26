package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

record HomeRowResponse(@NotNull UUID id, @NotNull String title, @NotNull RowLayout layout,
		@NotNull List<Item> items) {

	record Item(@NotNull UUID id, @NotNull ContentType type, @NotNull String title, String imageUrl, String imageCredit,
			String previewUrl, String previewCredit, @NotNull Integer releaseYear, Integer seasonCount,
			@NotNull Boolean top10, Badge badge, @NotNull String genre, @NotNull String maturityRating,
			String episodeTitle, Integer durationMinutes, Integer progressPercent) {
	}

	static HomeRowResponse from(HomeRow row, Locale locale) {
		return new HomeRowResponse(row.getId(), row.getTitle(locale), row.getLayout(),
				row.getItems().stream().map(item -> toItem(item, locale)).toList());
	}

	private static Item toItem(HomeRowItem item, Locale locale) {
		boolean movie = item.getMovie() != null;
		CatalogContent content = movie ? item.getMovie() : item.getSeries();
		return new Item(content.getId(), movie ? ContentType.MOVIE : ContentType.SERIES, content.getName(locale),
				content.getImageUrl(), content.getImageCredit(),
				content.getPreviewUrl(), content.getPreviewCredit(), content.getReleaseYear(),
				movie ? null : item.getSeries().getSeasonCount(), content.isTop10(), content.getBadge(), content.getGenre(locale),
				MaturityRatings.localize(content.getMaturityRating(), locale), item.getEpisodeTitle(locale), item.getDurationMinutes(),
				item.getProgressPercent());
	}
}
