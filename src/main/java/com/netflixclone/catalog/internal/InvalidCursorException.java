package com.netflixclone.catalog.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class InvalidCursorException extends ErrorResponseException {

	InvalidCursorException() {
		super(HttpStatus.BAD_REQUEST, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "The cursor is not valid. Start again from the first page.");
		problem.setProperty("code", "invalid_cursor");
		return problem;
	}
}
