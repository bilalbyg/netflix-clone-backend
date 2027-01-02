package com.netflixclone.catalog.internal;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "genre")
class Genre {

	@Id
	@GeneratedValue
	private UUID id;

	@Column(nullable = false, unique = true, length = 50)
	private String name;

	@ElementCollection
	@CollectionTable(name = "genre_translation", joinColumns = @JoinColumn(name = "genre_id"))
	@MapKeyColumn(name = "locale", length = 2)
	@Column(name = "name", length = 50)
	private Map<String, String> names = new HashMap<>();

	String getName(Locale locale) {
		return names.getOrDefault(locale.getLanguage(), name);
	}
}
