package com.netflixclone.identity.internal;

import com.fasterxml.jackson.annotation.JsonInclude;

/** The refresh token is present only for mobile; web receives it in an HttpOnly cookie. */
@JsonInclude(JsonInclude.Include.NON_NULL)
record SessionResponse(AccountResponse account, String accessToken, long expiresInSeconds, String refreshToken) {
}
