package com.netflixclone.profile.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class ProfileLimitReachedException extends ErrorResponseException {

	ProfileLimitReachedException() {
		super(HttpStatus.CONFLICT, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The account already has the maximum number of profiles.");
		problem.setProperty("code", "profile_limit_reached");
		return problem;
	}
}
