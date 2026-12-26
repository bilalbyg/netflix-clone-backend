package com.netflixclone.identity.internal;

import java.util.Locale;

/** Something to tell the user by mail. The secret is a verification code or a password reset token. */
record IdentityMail(Kind kind, String email, String secret, Locale locale) {

	enum Kind { VERIFICATION_CODE, PASSWORD_RESET }

	/** Without the secret, so that it never ends up in a log. */
	@Override
	public String toString() {
		return "IdentityMail[kind=" + kind + "]";
	}
}
