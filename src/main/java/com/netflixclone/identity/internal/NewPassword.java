package com.netflixclone.identity.internal;

import jakarta.validation.constraints.AssertTrue;
import java.nio.charset.StandardCharsets;

/** A request that sets a new password. */
interface NewPassword {

	String newPassword();

	/** BCrypt reads only the first 72 bytes, so a longer password would be silently cut. */
	@AssertTrue
	default boolean isNewPasswordShortEnoughForBcrypt() {
		return newPassword() == null || newPassword().getBytes(StandardCharsets.UTF_8).length <= 72;
	}
}
