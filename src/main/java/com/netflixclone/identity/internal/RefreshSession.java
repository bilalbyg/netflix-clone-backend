package com.netflixclone.identity.internal;

import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RefreshSession {

	private final DeviceSessions sessions;
	private final AccountRepository accounts;
	private final AccessTokens accessTokens;

	RefreshSession(DeviceSessions sessions, AccountRepository accounts, AccessTokens accessTokens) {
		this.sessions = sessions;
		this.accounts = accounts;
		this.accessTokens = accessTokens;
	}

	/**
	 * Swaps the token for a new one. Empty when it is not valid: an exception here would roll back
	 * the end of a stolen session.
	 */
	@Transactional
	Optional<Session> refresh(String refreshToken) {
		return sessions.lockDeviceOf(refreshToken).flatMap(device -> refresh(refreshToken, device));
	}

	private Optional<Session> refresh(String refreshToken, SignedInDevice device) {
		Instant now = Instant.now();
		if (!sessions.useToken(refreshToken, now) && !sessions.withdrawReplacement(refreshToken, now)) {
			if (sessions.wasUsed(refreshToken)) {
				// Two parties have the token and we cannot tell which one is the user, so both lose it.
				sessions.end(device.id());
			}
			return Optional.empty();
		}
		Account account = accounts.findById(device.accountId()).orElseThrow();
		return Optional.of(new Session(account, device.platform(),
				accessTokens.create(account.getId(), device.clientDeviceId(), now),
				sessions.replaceToken(refreshToken, device.id(), now)));
	}
}
