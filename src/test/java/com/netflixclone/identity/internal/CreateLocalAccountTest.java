package com.netflixclone.identity.internal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;

/** The password of the account is public, so it must never reach a shared database. */
class CreateLocalAccountTest {

	private final RegisterAccount registerAccount = mock();
	private final AccountRepository accounts = mock();
	private final JdbcConnectionDetails database = mock();

	private void start(String jdbcUrl) {
		given(database.getJdbcUrl()).willReturn(jdbcUrl);
		new CreateLocalAccount(registerAccount, accounts, database, "admin@example.com", "admin-password").run(null);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"jdbc:postgresql://localhost:5432/netflix",
			"jdbc:postgresql://localhost/netflix?loggerLevel=OFF",
			"jdbc:postgresql://127.0.0.1:5432/netflix",
			"jdbc:postgresql://[::1]:5432/netflix",
	})
	void should_create_the_account_in_a_database_on_this_computer(String jdbcUrl) {
		// When
		start(jdbcUrl);

		// Then
		verify(registerAccount).register("admin@example.com", "admin-password");
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"jdbc:postgresql://db.example.com:5432/netflix",
			"jdbc:postgresql://10.0.0.5/netflix",
			"jdbc:postgresql://localhost.example.com/netflix",
			"jdbc:postgresql://127.0.0.1.example.com/netflix",
			"jdbc:postgresql://localhost:5432,db.example.com:5432/netflix",
			"jdbc:postgresql://db.example.com/netflix?note=//localhost/",
	})
	void should_start_without_the_account_when_the_database_is_somewhere_else(String jdbcUrl) {
		// When
		start(jdbcUrl);

		// Then
		verify(registerAccount, never()).register(any(), any());
	}

	@Test
	void should_leave_an_existing_account_alone() {
		// Given
		given(registerAccount.register(any(), any())).willThrow(new EmailAlreadyRegisteredException());

		// When / Then no exception
		start("jdbc:postgresql://localhost:5432/netflix");
	}
}
