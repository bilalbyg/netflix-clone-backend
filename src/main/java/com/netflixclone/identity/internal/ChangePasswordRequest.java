package com.netflixclone.identity.internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record ChangePasswordRequest(@NotBlank String currentPassword, @NotNull @Size(min = 8) String newPassword)
		implements NewPassword {

	@Override
	public String toString() {
		return "ChangePasswordRequest[]";
	}
}
