package com.netflixclone.identity.internal;

/** A signed in device: the raw refresh token exists only here, the database keeps its hash. */
record Session(Account account, Platform platform, String accessToken, String refreshToken) {
}
