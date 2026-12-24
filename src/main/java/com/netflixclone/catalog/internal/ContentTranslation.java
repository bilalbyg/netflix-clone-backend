package com.netflixclone.catalog.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Texts of a title in one language. A null field means the original is used. */
@Embeddable
class ContentTranslation {

	@Column(length = 200)
	private String name;

	@Column(length = 2000)
	private String description;

	@Column(length = 50)
	private String genre;

	String getName() {
		return name;
	}

	String getDescription() {
		return description;
	}

	String getGenre() {
		return genre;
	}
}
