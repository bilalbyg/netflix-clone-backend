package com.netflixclone.identity.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class TooManyAttemptsException extends ErrorResponseException {

	TooManyAttemptsException() {
		super(HttpStatus.TOO_MANY_REQUESTS, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS,
				"Too many attempts. Try again later.");
		problem.setProperty("code", "too_many_attempts");
		return problem;
	}
}
