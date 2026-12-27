package com.netflixclone.profile.internal;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record ProfileResponse(@NotNull UUID id, @NotNull String name, @NotNull Boolean isKids, @NotNull Avatar avatar) {

	static ProfileResponse from(Profile profile) {
		return new ProfileResponse(profile.getId(), profile.getName(), profile.isKids(), profile.getAvatar());
	}
}
