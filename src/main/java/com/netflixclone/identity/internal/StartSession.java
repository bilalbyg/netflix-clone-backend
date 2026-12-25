package com.netflixclone.identity.internal;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class StartSession {

	private final JdbcClient jdbc;
	private final JwtEncoder jwtEncoder;
	private final IdentityProperties properties;

	StartSession(JdbcClient jdbc, JwtEncoder jwtEncoder, IdentityProperties properties) {
		this.jdbc = jdbc;
		this.jwtEncoder = jwtEncoder;
		this.properties = properties;
	}

	/** Opens a session on the device and ends the one it had before. */
	@Transactional
	Session start(Account account, DeviceRequest device) {
		Instant now = Instant.now();
		UUID deviceRow = saveDevice(account.getId(), device);
		jdbc.sql("delete from refresh_token where device_id = ?").param(deviceRow).update();

		String refreshToken = RefreshTokens.create();
		jdbc.sql("insert into refresh_token (device_id, token_hash, expires_at) values (?, ?, ?)")
				.params(deviceRow, RefreshTokens.hash(refreshToken),
						now.plus(properties.refreshTokenLifetime()).atOffset(ZoneOffset.UTC))
				.update();
		return new Session(account, device.platform(), accessToken(account, device, now), refreshToken);
	}

	/** One statement, so two sign ins from the same device cannot both insert it. */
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

	private String accessToken(Account account, DeviceRequest device, Instant now) {
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("netflix-clone")
				.subject(account.getId().toString())
				.claim("device_id", device.deviceId().toString())
				.issuedAt(now)
				.expiresAt(now.plus(properties.accessTokenLifetime()))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}
}
