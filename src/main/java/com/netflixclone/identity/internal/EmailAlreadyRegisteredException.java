package com.netflixclone.identity.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/** Carries a stable code so clients can translate the message themselves. */
class EmailAlreadyRegisteredException extends ErrorResponseException {

	EmailAlreadyRegisteredException() {
		super(HttpStatus.CONFLICT, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "This email is already registered.");
		problem.setProperty("code", "email_already_registered");
		return problem;
	}
}
