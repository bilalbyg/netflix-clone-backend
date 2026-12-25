package com.netflixclone.identity.internal;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class EndSession {

	private final DeviceSessions sessions;

	EndSession(DeviceSessions sessions) {
		this.sessions = sessions;
	}

	/**
	 * Ends the session of the device the token belongs to, even if the token was used in the meantime.
	 * An unknown token is ignored: that session is already over.
	 */
	@Transactional
	void end(String refreshToken) {
		Optional<SignedInDevice> device = sessions.lockDeviceOf(refreshToken);
		if (device.isEmpty()) {
			return;
		}
		// While we waited for the lock, a new login may have replaced this token. Its session is not ours to end.
		if (!sessions.exists(refreshToken)) {
			return;
		}
		sessions.end(device.get().id());
	}
}
