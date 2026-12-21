package com.netflixclone.catalog.internal;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "series")
class Series extends CatalogContent {

	@jakarta.persistence.Column(nullable = false)
	private int seasonCount;

	int getSeasonCount() {
		return seasonCount;
	}
}
