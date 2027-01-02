package com.netflixclone.catalog.internal;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.hibernate.annotations.Formula;

@Entity
@Table(name = "series")
class Series extends CatalogContent {

	@ElementCollection
	@CollectionTable(name = "series_translation", joinColumns = @JoinColumn(name = "series_id"))
	@MapKeyColumn(name = "locale", length = 2)
	private Map<String, ContentTranslation> translations = new HashMap<>();

	@Override
	Map<String, ContentTranslation> translations() {
		return translations;
	}

	/** Counted from the seasons, so the two can never disagree. */
	@Formula("(select count(*) from season s where s.series_id = id)")
	private int seasonCount;

	@OneToMany
	@JoinColumn(name = "series_id", nullable = false)
	@OrderBy("number")
	private List<Season> seasons = new ArrayList<>();

	List<Season> getSeasons() {
		return seasons;
	}

	int getSeasonCount() {
		return seasonCount;
	}
}
