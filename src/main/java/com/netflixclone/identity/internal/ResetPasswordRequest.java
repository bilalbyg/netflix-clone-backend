package com.netflixclone.identity.internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record ResetPasswordRequest(@NotBlank String token, @NotNull @Size(min = 8) String newPassword)
		implements NewPassword {

	@Override
	public String toString() {
		return "ResetPasswordRequest[]";
	}
}
