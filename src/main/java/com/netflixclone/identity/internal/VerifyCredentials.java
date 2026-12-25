package com.netflixclone.identity.internal;

import java.util.Locale;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class VerifyCredentials {

	private final AccountRepository accounts;
	private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
	private final String unknownAccountHash = passwords.encode("no account has this password");

	VerifyCredentials(AccountRepository accounts) {
		this.accounts = accounts;
	}

	Account verify(String email, String password) {
		Account account = accounts.findByEmail(email.strip().toLowerCase(Locale.ROOT)).orElse(null);
		// Hash for unknown emails too, so the response time does not reveal which emails exist.
		boolean matches = passwords.matches(password, account == null ? unknownAccountHash : account.getPasswordHash());
		if (account == null || !matches) {
			throw new InvalidCredentialsException();
		}
		return account;
	}
}
