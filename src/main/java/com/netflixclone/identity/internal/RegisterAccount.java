package com.netflixclone.identity.internal;

import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class RegisterAccount {

	private final AccountRepository accounts;
	private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

	RegisterAccount(AccountRepository accounts) {
		this.accounts = accounts;
	}

	Account register(String email, String password) {
		String normalized = email.toLowerCase(Locale.ROOT);
		if (accounts.existsByEmail(normalized)) {
			throw new EmailAlreadyRegisteredException();
		}
		try {
			return accounts.saveAndFlush(new Account(normalized, passwords.encode(password)));
		}
		catch (DataIntegrityViolationException e) {
			// Two requests can both pass the check above; the unique constraint stops the second one.
			throw new EmailAlreadyRegisteredException();
		}
	}
}
