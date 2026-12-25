package com.netflixclone.identity.internal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SignUp {

	private final RegisterAccount registerAccount;
	private final StartSession startSession;

	SignUp(RegisterAccount registerAccount, StartSession startSession) {
		this.registerAccount = registerAccount;
		this.startSession = startSession;
	}

	/** One transaction, so a session that cannot start leaves no account behind and the user can try again. */
	@Transactional
	Session signUp(RegisterRequest request) {
		Account account = registerAccount.register(request.email(), request.password());
		return startSession.start(account, request.device());
	}
}
