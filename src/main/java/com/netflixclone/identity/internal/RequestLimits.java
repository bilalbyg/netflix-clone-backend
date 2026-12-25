package com.netflixclone.identity.internal;

import java.time.Clock;

/** Slows down password guessing and mass registration. The counters live in memory, so a restart clears them. */
class RequestLimits {

	private final LoginAttempts loginsByAddressAndEmail;
	private final LoginAttempts loginsByAddress;
	private final LoginAttempts loginsByEmail;
	private final LoginAttempts registrationsByAddress;

	RequestLimits(IdentityProperties.Limits limits, Clock clock) {
		this.loginsByAddressAndEmail = new LoginAttempts(clock, limits.loginsPerAddressAndEmail(), limits.loginWindow());
		this.loginsByAddress = new LoginAttempts(clock, limits.loginsPerAddress(), limits.loginWindow());
		this.loginsByEmail = new LoginAttempts(clock, limits.loginsPerEmail(), limits.loginWindow());
		this.registrationsByAddress = new LoginAttempts(clock, limits.registrationsPerAddress(),
				limits.registrationWindow());
	}

	/**
	 * The email comes last: attempts that the first two refuse do not count for it, so one address
	 * alone cannot use up the attempts of an email and lock its owner out.
	 */
	void checkLogin(String address, String email) {
		boolean allowed = loginsByAddress.tryAttempt(address)
				&& loginsByAddressAndEmail.tryAttempt(pair(address, email))
				&& loginsByEmail.tryAttempt(email);
		if (!allowed) {
			throw new TooManyAttemptsException();
		}
	}

	/** The other two keep counting, or an attacker could clear them by signing in to an own account. */
	void loginSucceeded(String address, String email) {
		loginsByAddressAndEmail.reset(pair(address, email));
	}

	void checkRegistration(String address) {
		if (!registrationsByAddress.tryAttempt(address)) {
			throw new TooManyAttemptsException();
		}
	}

	private static String pair(String address, String email) {
		return address + " " + email;
	}
}
