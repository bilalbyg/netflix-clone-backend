package com.netflixclone.identity.internal;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ChangePassword {

	private final AccountRepository accounts;
	private final EndAccountSessions endAccountSessions;
	private final RequestLimits limits;
	private final JdbcClient jdbc;
	private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

	ChangePassword(AccountRepository accounts, EndAccountSessions endAccountSessions, RequestLimits limits,
			JdbcClient jdbc) {
		this.accounts = accounts;
		this.endAccountSessions = endAccountSessions;
		this.limits = limits;
		this.jdbc = jdbc;
	}

	/** Keeps the device that asked signed in. Whoever knew the old password is signed out everywhere else. */
	@Transactional
	void change(UUID accountId, UUID clientDeviceId, String currentPassword, String newPassword) {
		limits.checkPasswordChange(accountId);
		Account account = accounts.findById(accountId).orElseThrow(NotSignedInException::new);
		if (!passwords.matches(currentPassword, account.getPasswordHash())) {
			throw new WrongPasswordException();
		}
		accounts.changePassword(accountId, passwords.encode(newPassword));
		// A link that is already in the mailbox could undo the change.
		jdbc.sql("update password_reset_token set used_at = now() where account_id = ? and used_at is null")
				.param(accountId)
				.update();
		endAccountSessions.endAllExcept(accountId, clientDeviceId);
	}
}
