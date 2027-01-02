package com.netflixclone.catalog.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/** Texts of a title in one language. A null field means the original is used. */
@Embeddable
class ContentTranslation {

	@Column(length = 200)
	private String name;

	@Column(length = 2000)
	private String description;

	static String pick(Map<String, ContentTranslation> translations, Locale locale,
			Function<ContentTranslation, String> field, String original) {
		ContentTranslation translation = translations.get(locale.getLanguage());
		String text = translation == null ? null : field.apply(translation);
		return text == null ? original : text;
	}

	String getName() {
		return name;
	}

	String getDescription() {
		return description;
	}
}
