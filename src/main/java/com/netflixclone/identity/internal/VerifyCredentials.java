package com.netflixclone.identity.internal;

import java.util.Locale;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class VerifyCredentials {

	private final AccountRepository accounts;
	private final RequestLimits limits;
	private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
	private final String unknownAccountHash = passwords.encode("no account has this password");

	VerifyCredentials(AccountRepository accounts, RequestLimits limits) {
		this.accounts = accounts;
		this.limits = limits;
	}

	Account verify(String email, String password, String clientAddress) {
		// Normalized before counting, or changing the letter case would give new attempts.
		String normalized = email.strip().toLowerCase(Locale.ROOT);
		limits.checkLogin(clientAddress, normalized);
		Account account = accounts.findByEmail(normalized).orElse(null);
		// Hash for unknown emails too, so the response time does not reveal which emails exist.
		boolean matches = passwords.matches(password, account == null ? unknownAccountHash : account.getPasswordHash());
		if (account == null || !matches) {
			throw new InvalidCredentialsException();
		}
		limits.loginSucceeded(clientAddress, normalized);
		return account;
	}
}
