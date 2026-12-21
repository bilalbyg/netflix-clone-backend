package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

record HomeRowResponse(@NotNull UUID id, @NotNull String title, @NotNull RowLayout layout,
		@NotNull List<Item> items) {

	record Item(@NotNull UUID id, @NotNull ContentType type, @NotNull String title, String imageUrl,
			@NotNull Boolean top10, Badge badge, @NotNull String genre, @NotNull String maturityRating,
			String episodeTitle, Integer durationMinutes, Integer progressPercent) {
	}

	static HomeRowResponse from(HomeRow row) {
		return new HomeRowResponse(row.getId(), row.getTitle(), row.getLayout(),
				row.getItems().stream().map(HomeRowResponse::toItem).toList());
	}

	private static Item toItem(HomeRowItem item) {
		boolean movie = item.getMovie() != null;
		CatalogContent content = movie ? item.getMovie() : item.getSeries();
		return new Item(content.getId(), movie ? ContentType.MOVIE : ContentType.SERIES, content.getName(),
				content.getImageUrl(), content.isTop10(), content.getBadge(), content.getGenre(),
				content.getMaturityRating(), item.getEpisodeTitle(), item.getDurationMinutes(),
				item.getProgressPercent());
	}
}
