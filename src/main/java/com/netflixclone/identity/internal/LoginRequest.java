package com.netflixclone.identity.internal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

record LoginRequest(@NotBlank String email, @NotBlank String password, @NotNull @Valid DeviceRequest device) {

	@Override
	public String toString() {
		return "LoginRequest[email=" + email + "]";
	}
}
