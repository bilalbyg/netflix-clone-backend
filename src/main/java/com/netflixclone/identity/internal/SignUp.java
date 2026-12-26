package com.netflixclone.identity.internal;

import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SignUp {

	private final RegisterAccount registerAccount;
	private final StartSession startSession;
	private final VerifyEmail verifyEmail;

	SignUp(RegisterAccount registerAccount, StartSession startSession, VerifyEmail verifyEmail) {
		this.registerAccount = registerAccount;
		this.startSession = startSession;
		this.verifyEmail = verifyEmail;
	}

	/** One transaction, so a session that cannot start leaves no account behind and the user can try again. */
	@Transactional
	Session signUp(RegisterRequest request, Locale locale) {
		Account account = registerAccount.register(request.email(), request.password());
		verifyEmail.sendCode(account, locale);
		return startSession.start(account, request.device());
	}
}
