package com.netflixclone.identity.internal;

/** Sent by mobile only; web sends the token in its cookie. */
record RefreshTokenRequest(String refreshToken) {

	@Override
	public String toString() {
		return "RefreshTokenRequest[]";
	}
}
