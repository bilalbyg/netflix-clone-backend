package com.netflixclone.identity.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class InvalidResetTokenException extends ErrorResponseException {

	InvalidResetTokenException() {
		super(HttpStatus.BAD_REQUEST, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "The link is invalid, expired or already used.");
		problem.setProperty("code", "invalid_reset_token");
		return problem;
	}
}
