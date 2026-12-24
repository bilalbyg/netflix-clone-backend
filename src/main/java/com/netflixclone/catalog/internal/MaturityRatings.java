package com.netflixclone.catalog.internal;

import java.util.Locale;

/** Ratings such as 7+ read the same everywhere; only the general audience one is a word. */
final class MaturityRatings {

	private static final String GENERAL = "Genel";

	private MaturityRatings() {
	}

	static String localize(String rating, Locale locale) {
		if (!GENERAL.equals(rating)) {
			return rating;
		}
		return switch (locale.getLanguage()) {
			case "tr" -> GENERAL;
			case "fr" -> "Tout public";
			default -> "All";
		};
	}
}
