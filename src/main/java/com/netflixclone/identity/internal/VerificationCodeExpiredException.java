package com.netflixclone.identity.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class VerificationCodeExpiredException extends ErrorResponseException {

	VerificationCodeExpiredException() {
		super(HttpStatus.BAD_REQUEST, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "The code can no longer be used. Request a new one.");
		problem.setProperty("code", "verification_code_expired");
		return problem;
	}
}
