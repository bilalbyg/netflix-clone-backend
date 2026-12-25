package com.netflixclone.identity.internal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

record RegisterRequest(
		@NotBlank @Email @Size(max = 254) String email,
		@NotNull @Size(min = 8) String password,
		@NotNull @Valid DeviceRequest device) {

	RegisterRequest {
		email = email == null ? null : email.strip();
	}

	/** BCrypt reads only the first 72 bytes, so a longer password would be silently cut. */
	@AssertTrue
	boolean isPasswordShortEnoughForBcrypt() {
		return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
	}

	@Override
	public String toString() {
		return "RegisterRequest[email=" + email + "]";
	}
}
