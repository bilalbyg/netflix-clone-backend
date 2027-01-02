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
@Table(name = "episode")
class Episode {

	@Id
	@GeneratedValue
	private UUID id;

	@Column(nullable = false)
	private int number;

	@Column(nullable = false, length = 200)
	private String name;

	@Column(nullable = false, length = 2000)
	private String description;

	@Column(nullable = false)
	private int durationSeconds;

	@ElementCollection
	@CollectionTable(name = "episode_translation", joinColumns = @JoinColumn(name = "episode_id"))
	@MapKeyColumn(name = "locale", length = 2)
	private Map<String, ContentTranslation> translations = new HashMap<>();

	UUID getId() {
		return id;
	}

	int getNumber() {
		return number;
	}

	String getName(Locale locale) {
		return ContentTranslation.pick(translations, locale, ContentTranslation::getName, name);
	}

	String getDescription(Locale locale) {
		return ContentTranslation.pick(translations, locale, ContentTranslation::getDescription, description);
	}

	int getDurationSeconds() {
		return durationSeconds;
	}
}
