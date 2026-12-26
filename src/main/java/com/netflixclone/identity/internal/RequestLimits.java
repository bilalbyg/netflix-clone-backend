package com.netflixclone.identity.internal;

import java.time.Clock;
import java.util.UUID;

/** Slows down password guessing, mass registration and mail flooding. The counters live in memory, so a restart clears them. */
class RequestLimits {

	private final LoginAttempts loginsByAddressAndEmail;
	private final LoginAttempts loginsByAddress;
	private final LoginAttempts loginsByEmail;
	private final LoginAttempts registrationsByAddress;
	private final LoginAttempts passwordChangesByAccount;
	private final LoginAttempts verificationMailsByAccount;
	private final LoginAttempts resetMailsByAddressAndEmail;
	private final LoginAttempts resetMailsByAddress;
	private final LoginAttempts resetMailsByEmail;

	RequestLimits(IdentityProperties.Limits limits, Clock clock) {
		this.loginsByAddressAndEmail = new LoginAttempts(clock, limits.loginsPerAddressAndEmail(), limits.loginWindow());
		this.loginsByAddress = new LoginAttempts(clock, limits.loginsPerAddress(), limits.loginWindow());
		this.loginsByEmail = new LoginAttempts(clock, limits.loginsPerEmail(), limits.loginWindow());
		this.registrationsByAddress = new LoginAttempts(clock, limits.registrationsPerAddress(),
				limits.registrationWindow());
		this.passwordChangesByAccount = new LoginAttempts(clock, limits.passwordChangesPerAccount(), limits.loginWindow());
		this.verificationMailsByAccount = new LoginAttempts(clock, limits.verificationMailsPerAccount(),
				limits.mailWindow());
		this.resetMailsByAddressAndEmail = new LoginAttempts(clock, limits.resetMailsPerAddressAndEmail(),
				limits.mailWindow());
		this.resetMailsByAddress = new LoginAttempts(clock, limits.resetMailsPerAddress(), limits.mailWindow());
		this.resetMailsByEmail = new LoginAttempts(clock, limits.resetMailsPerEmail(), limits.mailWindow());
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

	/**
	 * After a login or a password reset, which both prove that this is the owner. The other two keep
	 * counting, or an attacker could clear them by signing in to an own account.
	 */
	void ownerProved(String address, String email) {
		loginsByAddressAndEmail.reset(pair(address, email));
	}

	void checkRegistration(String address) {
		if (!registrationsByAddress.tryAttempt(address)) {
			throw new TooManyAttemptsException();
		}
	}

	/** A stolen access token must not be enough to guess the password. */
	void checkPasswordChange(UUID accountId) {
		check(passwordChangesByAccount.tryAttempt(accountId.toString()));
	}

	void checkVerificationMail(UUID accountId) {
		check(mayMailVerification(accountId));
	}

	/** For a mail that the user did not ask for: when the limit is reached it is left out, without an error. */
	boolean mayMailVerification(UUID accountId) {
		return verificationMailsByAccount.tryAttempt(accountId.toString());
	}

	/** Counts unknown emails too, so the limit does not reveal which ones have an account. */
	void checkResetMail(String address, String email) {
		check(resetMailsByAddress.tryAttempt(address)
				&& resetMailsByAddressAndEmail.tryAttempt(pair(address, email))
				&& resetMailsByEmail.tryAttempt(email));
	}

	private static void check(boolean allowed) {
		if (!allowed) {
			throw new TooManyAttemptsException();
		}
	}

	private static String pair(String address, String email) {
		return address + " " + email;
	}
}
