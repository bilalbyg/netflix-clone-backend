package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** One page of a catalog list. Without a next cursor it is the last page. */
record CatalogPageResponse(@NotNull List<CatalogItemResponse> items, String nextCursor) {

	record CatalogItemResponse(@NotNull UUID id, @NotNull String title, @NotNull String genre,
			@NotNull Integer releaseYear, @NotNull String maturityRating, String imageUrl, String imageCredit) {

		static CatalogItemResponse from(CatalogContent content, Locale locale) {
			return new CatalogItemResponse(content.getId(), content.getName(locale), content.getGenre(locale),
					content.getReleaseYear(), MaturityRatings.localize(content.getMaturityRating(), locale),
					content.getImageUrl(), content.getImageCredit());
		}
	}

	/** Expects one title more than the page holds, if there is one: it proves that another page follows. */
	static CatalogPageResponse from(List<? extends CatalogContent> found, int limit, Locale locale) {
		boolean more = found.size() > limit;
		List<? extends CatalogContent> page = more ? found.subList(0, limit) : found;
		return new CatalogPageResponse(page.stream().map(content -> CatalogItemResponse.from(content, locale)).toList(),
				more ? CatalogCursor.of(page.getLast()).encode() : null);
	}
}
