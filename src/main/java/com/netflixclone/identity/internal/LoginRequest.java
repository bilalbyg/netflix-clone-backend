package com.netflixclone.identity.internal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record LoginRequest(@NotBlank @Size(max = 254) String email, @NotBlank String password, @NotNull @Valid DeviceRequest device) {

	@Override
	public String toString() {
		return "LoginRequest[email=" + email + "]";
	}
}
