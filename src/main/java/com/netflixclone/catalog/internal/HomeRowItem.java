package com.netflixclone.catalog.internal;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** One card in a row. The database guarantees that exactly one of movie and series is set. */
@Entity
@Table(name = "home_row_item")
class HomeRowItem {

	@Id
	@GeneratedValue
	private UUID id;

	@ElementCollection
	@CollectionTable(name = "home_row_item_translation", joinColumns = @JoinColumn(name = "item_id"))
	@MapKeyColumn(name = "locale", length = 2)
	@Column(name = "episode_title", length = 200)
	private Map<String, String> episodeTitles = new HashMap<>();

	private int position;

	@ManyToOne(fetch = FetchType.LAZY)
	private Movie movie;

	@ManyToOne(fetch = FetchType.LAZY)
	private Series series;

	private String episodeTitle;

	private Integer durationMinutes;

	private Integer progressPercent;

	String getEpisodeTitle(Locale locale) {
		return episodeTitles.getOrDefault(locale.getLanguage(), episodeTitle);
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
