package com.netflixclone.identity.internal;

import java.time.Instant;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class StartSession {

	private final JdbcClient jdbc;
	private final DeviceSessions sessions;
	private final AccessTokens accessTokens;

	StartSession(JdbcClient jdbc, DeviceSessions sessions, AccessTokens accessTokens) {
		this.jdbc = jdbc;
		this.sessions = sessions;
		this.accessTokens = accessTokens;
	}

	/** Opens a session on the device and ends the one it had before. */
	@Transactional
	Session start(Account account, DeviceRequest device) {
		Instant now = Instant.now();
		UUID deviceRow = saveDevice(account.getId(), device);
		sessions.end(deviceRow);
		String refreshToken = sessions.addToken(deviceRow, now);
		String accessToken = accessTokens.create(account.getId(), device.deviceId(), now);
		return new Session(account, device.platform(), accessToken, refreshToken);
	}

	/**
	 * One statement, so two sign ins from the same device cannot both insert it. It also locks the
	 * device row, which DeviceSessions relies on.
	 */
	private UUID saveDevice(UUID accountId, DeviceRequest device) {
		return jdbc.sql("""
				insert into device (account_id, client_device_id, platform, app_version)
				values (?, ?, ?, ?)
				on conflict (account_id, client_device_id) do update
				set platform = excluded.platform, app_version = excluded.app_version, last_sign_in_at = now()
				returning id
				""")
				.params(accountId, device.deviceId(), device.platform().name(), device.appVersion())
				.query(UUID.class)
				.single();
	}
}
