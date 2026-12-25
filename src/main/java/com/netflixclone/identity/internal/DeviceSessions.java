package com.netflixclone.identity.internal;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * The refresh tokens of a device. Sign in, refresh and logout all lock the device row first, so on
 * one device they run one after the other and none of them misses a token the other just added.
 */
@Component
@Transactional(propagation = Propagation.MANDATORY)
class DeviceSessions {

	private final JdbcClient jdbc;
	private final IdentityProperties properties;

	DeviceSessions(JdbcClient jdbc, IdentityProperties properties) {
		this.jdbc = jdbc;
		this.properties = properties;
	}

	/** Finds the device of a token, used or not, and holds its lock until the transaction ends. */
	Optional<SignedInDevice> lockDeviceOf(String refreshToken) {
		return jdbc.sql("""
				select d.id, d.account_id, d.client_device_id, d.platform
				from device d join refresh_token t on t.device_id = d.id
				where t.token_hash = ?
				for update of d
				""")
				.param(RefreshTokens.hash(refreshToken))
				.query(SignedInDevice.class)
				.optional();
	}

	/** Creates a token for the device and returns it; only its hash is stored. */
	String addToken(UUID deviceId, Instant now) {
		String refreshToken = RefreshTokens.create();
		jdbc.sql("insert into refresh_token (device_id, token_hash, expires_at) values (?, ?, ?)")
				.params(deviceId, RefreshTokens.hash(refreshToken),
						now.plus(properties.refreshTokenLifetime()).atOffset(ZoneOffset.UTC))
				.update();
		return refreshToken;
	}

	/** One statement checks and marks the token, so it can never be used twice. */
	boolean useToken(String refreshToken, Instant now) {
		return jdbc.sql("""
				update refresh_token set used_at = :now
				where token_hash = :hash and used_at is null and expires_at > :now
				""")
				.param("now", now.atOffset(ZoneOffset.UTC))
				.param("hash", RefreshTokens.hash(refreshToken))
				.update() == 1;
	}

	/**
	 * Swaps a token that was just used for a new one. The database remembers the pair, so
	 * withdrawReplacement can find the new token.
	 */
	String replaceToken(String usedToken, UUID deviceId, Instant now) {
		String replacement = addToken(deviceId, now);
		jdbc.sql("""
				update refresh_token
				set replaced_by = (select id from refresh_token where token_hash = :replacement)
				where token_hash = :used
				""")
				.param("replacement", RefreshTokens.hash(replacement))
				.param("used", RefreshTokens.hash(usedToken))
				.update();
		return replacement;
	}

	/**
	 * A client that never received the answer of a refresh sends its old token again. True when that
	 * may be the case: the token was used only just now and its replacement was not used yet. The
	 * replacement is then marked as used, so the device never has two usable tokens.
	 */
	boolean withdrawReplacement(String usedToken, Instant now) {
		return jdbc.sql("""
				update refresh_token replacement set used_at = :now
				from refresh_token used
				where used.token_hash = :hash and used.used_at > :graceStart
				and replacement.id = used.replaced_by and replacement.used_at is null
				""")
				.param("now", now.atOffset(ZoneOffset.UTC))
				.param("graceStart", now.minus(properties.refreshTokenGracePeriod()).atOffset(ZoneOffset.UTC))
				.param("hash", RefreshTokens.hash(usedToken))
				.update() == 1;
	}

	boolean wasUsed(String refreshToken) {
		return jdbc.sql("select exists (select 1 from refresh_token where token_hash = ? and used_at is not null)")
				.param(RefreshTokens.hash(refreshToken))
				.query(Boolean.class)
				.single();
	}

	/** Asks the database again: after waiting for the lock, the token may be gone. A used token still exists. */
	boolean exists(String refreshToken) {
		return jdbc.sql("select exists (select 1 from refresh_token where token_hash = ?)")
				.param(RefreshTokens.hash(refreshToken))
				.query(Boolean.class)
				.single();
	}

	void end(UUID deviceId) {
		jdbc.sql("delete from refresh_token where device_id = ?").param(deviceId).update();
	}
}
