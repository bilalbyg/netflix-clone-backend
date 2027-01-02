package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

record SeriesDetailResponse(@NotNull UUID id, @NotNull String title, @NotNull String description,
		@NotNull String genre, @NotNull Integer releaseYear, @NotNull String maturityRating, String imageUrl,
		String imageCredit, String previewUrl, String previewCredit, @NotNull String attribution,
		@NotNull String attributionUrl, @NotNull List<SeasonResponse> seasons) {

	record SeasonResponse(@NotNull UUID id, @NotNull Integer number, @NotNull List<EpisodeResponse> episodes) {

		static SeasonResponse from(Season season, Locale locale) {
			return new SeasonResponse(season.getId(), season.getNumber(),
					season.getEpisodes().stream().map(episode -> EpisodeResponse.from(episode, locale)).toList());
		}
	}

	record EpisodeResponse(@NotNull UUID id, @NotNull Integer number, @NotNull String title,
			@NotNull String description, @NotNull Integer durationSeconds) {

		static EpisodeResponse from(Episode episode, Locale locale) {
			return new EpisodeResponse(episode.getId(), episode.getNumber(), episode.getName(locale),
					episode.getDescription(locale), episode.getDurationSeconds());
		}
	}

	static SeriesDetailResponse from(Series series, Locale locale) {
		return new SeriesDetailResponse(series.getId(), series.getName(locale), series.getDescription(locale),
				series.getGenre(locale), series.getReleaseYear(),
				MaturityRatings.localize(series.getMaturityRating(), locale), series.getImageUrl(),
				series.getImageCredit(), series.getPreviewUrl(), series.getPreviewCredit(), series.getAttribution(),
				series.getAttributionUrl(),
				series.getSeasons().stream().map(season -> SeasonResponse.from(season, locale)).toList());
	}
}
