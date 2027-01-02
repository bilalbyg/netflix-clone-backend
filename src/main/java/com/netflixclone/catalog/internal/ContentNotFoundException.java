package com.netflixclone.catalog.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class ContentNotFoundException extends ErrorResponseException {

	ContentNotFoundException() {
		super(HttpStatus.NOT_FOUND, problem(), null);
	}

	private static ProblemDetail problem() {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "There is no such title in the catalog.");
		problem.setProperty("code", "content_not_found");
		return problem;
	}
}
