package com.netflixclone.identity.internal;

import java.time.Duration;
import org.springframework.http.ResponseCookie;

/** The cookie that keeps the refresh token of a browser. */
final class RefreshCookies {

	static final String NAME = "refresh_token";

	private RefreshCookies() {
	}

	static ResponseCookie expired() {
		return create("", Duration.ZERO);
	}

	/** Scripts cannot read it, other sites cannot send it, and only the auth endpoints receive it. */
	static ResponseCookie create(String token, Duration maxAge) {
		return ResponseCookie.from(NAME, token)
				.httpOnly(true)
				.secure(true)
				.sameSite("Strict")
				.path(AuthController.PATH)
				.maxAge(maxAge)
				.build();
	}
}
