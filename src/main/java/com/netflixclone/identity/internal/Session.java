package com.netflixclone.identity.internal;

/** A signed in device: the raw refresh token exists only here, the database keeps its hash. */
record Session(Account account, Platform platform, String accessToken, String refreshToken) {

	/** Without the tokens, so that they never end up in a log. */
	@Override
	public String toString() {
		return "Session[account=" + account.getId() + ", platform=" + platform + "]";
	}
}
