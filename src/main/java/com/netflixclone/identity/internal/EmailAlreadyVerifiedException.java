package com.netflixclone.identity.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class EmailAlreadyVerifiedException extends ErrorResponseException {

	EmailAlreadyVerifiedException() {
		super(HttpStatus.CONFLICT, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The email address is already verified. Refresh the session.");
		problem.setProperty("code", "email_already_verified");
		return problem;
	}
}
