package com.netflixclone.profile.internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The name has no control characters: PostgreSQL cannot store all of them. */
record CreateProfileRequest(
		@NotBlank @Size(max = 50) @Pattern(regexp = "\\P{Cntrl}*") String name,
		@NotNull Boolean isKids,
		@NotNull Avatar avatar) {

	CreateProfileRequest {
		name = name == null ? null : name.strip();
	}
}
