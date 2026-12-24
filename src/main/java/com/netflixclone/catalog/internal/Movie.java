package com.netflixclone.catalog.internal;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "movie")
class Movie extends CatalogContent {

	@ElementCollection
	@CollectionTable(name = "movie_translation", joinColumns = @JoinColumn(name = "movie_id"))
	@MapKeyColumn(name = "locale", length = 2)
	private Map<String, ContentTranslation> translations = new HashMap<>();

	@Override
	Map<String, ContentTranslation> translations() {
		return translations;
	}
}
