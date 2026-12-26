package com.netflixclone.identity.internal;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lets a user who forgot the password choose a new one, with a link sent to the email of the account. */
@Service
class ResetPassword {

	private record ResetToken(UUID accountId, OffsetDateTime expiresAt, OffsetDateTime usedAt) {
	}

	private final JdbcClient jdbc;
	private final AccountRepository accounts;
	private final EndAccountSessions endAccountSessions;
	private final IdentityProperties properties;
	private final ApplicationEventPublisher events;
	private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

	ResetPassword(JdbcClient jdbc, AccountRepository accounts, EndAccountSessions endAccountSessions,
			IdentityProperties properties, ApplicationEventPublisher events) {
		this.jdbc = jdbc;
		this.accounts = accounts;
		this.endAccountSessions = endAccountSessions;
		this.properties = properties;
		this.events = events;
	}

	/** In another thread, so the response time does not reveal whether the email has an account. */
	@Async
	@Transactional
	public void sendLink(String email, Locale locale) {
		accounts.findByEmail(email).ifPresent(account -> {
			// The same kind of random token as a refresh token.
			String token = RefreshTokens.create();
			jdbc.sql("insert into password_reset_token (account_id, token_hash, expires_at) values (?, ?, ?)")
					.params(account.getId(), RefreshTokens.hash(token),
							Instant.now().plus(properties.resetTokenLifetime()).atOffset(ZoneOffset.UTC))
					.update();
			events.publishEvent(new IdentityMail(IdentityMail.Kind.PASSWORD_RESET, email, token, locale));
		});
	}

	/** Returns the email of the account. */
	@Transactional
	public String reset(String token, String newPassword) {
		Instant now = Instant.now();
		// TODO race condition, see docs/learning/password-reset-race.md
		Optional<ResetToken> found = jdbc.sql(
				"select account_id, expires_at, used_at from password_reset_token where token_hash = ?")
				.param(RefreshTokens.hash(token))
				.query(ResetToken.class)
				.optional();
		if (found.isEmpty() || found.get().usedAt() != null || found.get().expiresAt().toInstant().isBefore(now)) {
			throw new InvalidResetTokenException();
		}
		UUID accountId = found.get().accountId();
		accounts.changePassword(accountId, passwords.encode(newPassword));
		// Every open link of the account, not only this one.
		jdbc.sql("update password_reset_token set used_at = ? where account_id = ? and used_at is null")
				.params(now.atOffset(ZoneOffset.UTC), accountId)
				.update();
		// Only the owner of the mailbox has the link, so it proves the email as well.
		accounts.markEmailVerified(accountId, now);
		endAccountSessions.endAll(accountId);
		return accounts.findById(accountId).orElseThrow().getEmail();
	}
}
