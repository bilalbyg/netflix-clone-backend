package com.netflixclone.profile.internal;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CreateProfile {

	private static final int MAX_PROFILES = 5;

	private final ProfileRepository profiles;

	CreateProfile(ProfileRepository profiles) {
		this.profiles = profiles;
	}

	// TODO race condition, see docs/learning/profile-limit-race.md
	@Transactional
	Profile create(UUID accountId, String name, boolean kids, Avatar avatar) {
		if (profiles.countByAccountId(accountId) >= MAX_PROFILES) {
			throw new ProfileLimitReachedException();
		}
		return profiles.save(new Profile(accountId, name, kids, avatar));
	}
}
