package com.netflixclone.identity.internal;

import java.time.Instant;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Creates an account to try the app with. Its password is public, so it must exist only in local development. */
@Component
@Profile("local")
class CreateLocalAccount implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(CreateLocalAccount.class);
	/** One host only: a list such as localhost,db.example.com does not match. */
	private static final Pattern DATABASE_ON_THIS_COMPUTER = Pattern.compile(
			"jdbc:postgresql://(localhost|127(\\.\\d{1,3}){3}|\\[::1])(:\\d+)?/.*");

	private final RegisterAccount registerAccount;
	private final AccountRepository accounts;
	private final JdbcConnectionDetails database;
	private final String email;
	private final String password;

	CreateLocalAccount(RegisterAccount registerAccount, AccountRepository accounts, JdbcConnectionDetails database,
			@Value("${identity.local-account.email}") String email,
			@Value("${identity.local-account.password}") String password) {
		this.registerAccount = registerAccount;
		this.accounts = accounts;
		this.database = database;
		this.email = email;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (!DATABASE_ON_THIS_COMPUTER.matcher(database.getJdbcUrl()).matches()) {
			// The URL is not logged, because it may contain a password.
			log.warn("The local test account was not created: the database is not on localhost. "
					+ "Its password is public, so the local profile must not be used with a shared database.");
			return;
		}
		try {
			registerAccount.register(email, password);
		}
		catch (EmailAlreadyRegisteredException e) {
			// Created on an earlier start. Left as it is, because its password may have been changed.
		}
		// Nobody can read mails to this address, so no code could verify it.
		accounts.findByEmail(email).ifPresent(account -> accounts.markEmailVerified(account.getId(), Instant.now()));
	}
}
