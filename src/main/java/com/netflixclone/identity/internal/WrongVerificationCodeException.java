package com.netflixclone.identity.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class WrongVerificationCodeException extends ErrorResponseException {

	WrongVerificationCodeException() {
		super(HttpStatus.BAD_REQUEST, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "The code is wrong.");
		problem.setProperty("code", "wrong_verification_code");
		return problem;
	}
}
