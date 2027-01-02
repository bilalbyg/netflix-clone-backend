package com.netflixclone.catalog.internal;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.UUID;

/** Points at the last title of a page. Clients send it back unchanged and must not read it. */
record CatalogCursor(Instant createdAt, UUID id) {

	private static final String SEPARATOR = "|";

	/** Later dates do not fit into the database and would fail there. */
	private static final Instant LATEST = Instant.parse("9999-12-31T23:59:59Z");

	static CatalogCursor of(CatalogContent content) {
		return new CatalogCursor(content.getCreatedAt(), content.getId());
	}

	static CatalogCursor decode(String text) {
		try {
			String decoded = new String(Base64.getUrlDecoder().decode(text), StandardCharsets.UTF_8);
			int separator = decoded.indexOf(SEPARATOR);
			if (separator < 0) {
				throw new InvalidCursorException();
			}
			Instant createdAt = Instant.parse(decoded.substring(0, separator));
			if (createdAt.isBefore(Instant.EPOCH) || createdAt.isAfter(LATEST)) {
				throw new InvalidCursorException();
			}
			return new CatalogCursor(createdAt, UUID.fromString(decoded.substring(separator + 1)));
		}
		catch (DateTimeParseException | IllegalArgumentException e) {
			throw new InvalidCursorException();
		}
	}

	String encode() {
		return Base64.getUrlEncoder().withoutPadding()
				.encodeToString((createdAt + SEPARATOR + id).getBytes(StandardCharsets.UTF_8));
	}
}
