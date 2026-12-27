package com.netflixclone.identity;

import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;

/** The account that sent a request. Other modules learn it from here and not from the token itself. */
public record SignedInAccount(UUID id) {

	public static SignedInAccount from(Jwt accessToken) {
		return new SignedInAccount(UUID.fromString(accessToken.getSubject()));
	}
}
