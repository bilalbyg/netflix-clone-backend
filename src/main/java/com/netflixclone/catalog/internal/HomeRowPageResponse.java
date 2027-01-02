package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Locale;

/** One page of the home rows. Without a next cursor it is the last page. */
record HomeRowPageResponse(@NotNull List<HomeRowResponse> items, String nextCursor) {

	/** Expects one row more than the page holds, if there is one: it proves that another page follows. */
	static HomeRowPageResponse from(List<HomeRow> found, int limit, Locale locale) {
		boolean more = found.size() > limit;
		List<HomeRow> page = more ? found.subList(0, limit) : found;
		return new HomeRowPageResponse(page.stream().map(row -> HomeRowResponse.from(row, locale)).toList(),
				more ? new HomeRowCursor(page.getLast().getPosition()).encode() : null);
	}
}
