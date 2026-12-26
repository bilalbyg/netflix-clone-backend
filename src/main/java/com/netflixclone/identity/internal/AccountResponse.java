package com.netflixclone.identity.internal;

import java.util.UUID;

record AccountResponse(UUID id, String email, boolean emailVerified) {

	static AccountResponse from(Account account) {
		return new AccountResponse(account.getId(), account.getEmail(), account.isEmailVerified());
	}
}
