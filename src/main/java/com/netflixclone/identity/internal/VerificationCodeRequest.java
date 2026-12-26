package com.netflixclone.identity.internal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

record VerificationCodeRequest(@NotNull @Pattern(regexp = "[0-9]{6}") String code) {

	@Override
	public String toString() {
		return "VerificationCodeRequest[]";
	}
}
