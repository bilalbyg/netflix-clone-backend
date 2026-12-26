package com.netflixclone.identity.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class EmailNotVerifiedException extends ErrorResponseException {

	EmailNotVerifiedException() {
		super(HttpStatus.FORBIDDEN, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Verify the email address of the account first.");
		problem.setProperty("code", "email_not_verified");
		return problem;
	}
}
