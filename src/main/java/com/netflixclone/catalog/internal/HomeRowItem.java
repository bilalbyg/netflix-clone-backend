package com.netflixclone.catalog.internal;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

/** One card in a row. The database guarantees that exactly one of movie and series is set. */
@Entity
@Table(name = "home_row_item")
class HomeRowItem {

	@Id
	@GeneratedValue
	private UUID id;

	private int position;

	@ManyToOne(fetch = FetchType.LAZY)
	private Movie movie;

	@ManyToOne(fetch = FetchType.LAZY)
	private Series series;

	private String episodeTitle;

	private Integer durationMinutes;

	private Integer progressPercent;

	String getEpisodeTitle() {
		return episodeTitle;
	}

	Integer getDurationMinutes() {
		return durationMinutes;
	}

	Integer getProgressPercent() {
		return progressPercent;
	}

	Movie getMovie() {
		return movie;
	}

	Series getSeries() {
		return series;
	}
}
