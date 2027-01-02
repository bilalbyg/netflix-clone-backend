package com.netflixclone.catalog.internal;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Points at the last row of a page. No two rows share a position, so it is enough on its own. */
record HomeRowCursor(int position) {

	static HomeRowCursor decode(String text) {
		try {
			return new HomeRowCursor(
					Integer.parseInt(new String(Base64.getUrlDecoder().decode(text), StandardCharsets.UTF_8)));
		}
		catch (IllegalArgumentException e) {
			throw new InvalidCursorException();
		}
	}

	String encode() {
		return Base64.getUrlEncoder().withoutPadding()
				.encodeToString(String.valueOf(position).getBytes(StandardCharsets.UTF_8));
	}
}
