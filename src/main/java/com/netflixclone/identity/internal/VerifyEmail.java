package com.netflixclone.identity.internal;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Proves that the email of an account belongs to the user, with a short code sent to it. */
@Service
class VerifyEmail {

	enum Result { VERIFIED, WRONG_CODE, CODE_EXPIRED }

	/** Six digits are easy to guess, so only a few guesses are allowed per code. */
	private static final int MAX_ATTEMPTS = 5;
	private static final SecureRandom RANDOM = new SecureRandom();

	private record OpenCode(String codeHash, int attempts, OffsetDateTime expiresAt) {
	}

	private final JdbcClient jdbc;
	private final AccountRepository accounts;
	private final IdentityProperties properties;
	private final ApplicationEventPublisher events;

	VerifyEmail(JdbcClient jdbc, AccountRepository accounts, IdentityProperties properties,
			ApplicationEventPublisher events) {
		this.jdbc = jdbc;
		this.accounts = accounts;
		this.properties = properties;
		this.events = events;
	}

	/** Mails a new code, which replaces the one before it. */
	@Transactional
	void sendCode(Account account, Locale locale) {
		String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
		jdbc.sql("""
				insert into email_verification (account_id, code_hash, expires_at) values (?, ?, ?)
				on conflict (account_id) do update
				set code_hash = excluded.code_hash, expires_at = excluded.expires_at, attempts = 0
				""")
				.params(account.getId(), hash(account.getId(), code),
						Instant.now().plus(properties.verificationCodeLifetime()).atOffset(ZoneOffset.UTC))
				.update();
		events.publishEvent(new IdentityMail(IdentityMail.Kind.VERIFICATION_CODE, account.getEmail(), code, locale));
	}

	/** False when the last code expired or was guessed too often, so the user needs a new one. */
	boolean hasUsableCode(UUID accountId) {
		return jdbc.sql("""
				select exists (select 1 from email_verification
				where account_id = ? and attempts < ? and expires_at > ?)
				""")
				.params(accountId, MAX_ATTEMPTS, Instant.now().atOffset(ZoneOffset.UTC))
				.query(Boolean.class)
				.single();
	}

	/** Returns the result instead of throwing: an exception would roll back the counted attempt. */
	@Transactional
	Result verify(UUID accountId, String code) {
		// TODO race condition, see docs/learning/identity-races.md, exercise 1
		Optional<OpenCode> open = jdbc.sql(
				"select code_hash, attempts, expires_at from email_verification where account_id = ?")
				.param(accountId)
				.query(OpenCode.class)
				.optional();
		if (open.isEmpty() || open.get().attempts() >= MAX_ATTEMPTS
				|| open.get().expiresAt().toInstant().isBefore(Instant.now())) {
			return Result.CODE_EXPIRED;
		}
		if (!open.get().codeHash().equals(hash(accountId, code))) {
			jdbc.sql("update email_verification set attempts = ? where account_id = ?")
					.params(open.get().attempts() + 1, accountId)
					.update();
			return Result.WRONG_CODE;
		}
		jdbc.sql("delete from email_verification where account_id = ?").param(accountId).update();
		accounts.markEmailVerified(accountId, Instant.now());
		return Result.VERIFIED;
	}

	/** With the account, so equal codes of two accounts do not look equal in the database. */
	private static String hash(UUID accountId, String code) {
		return RefreshTokens.hash(accountId + ":" + code);
	}
}
