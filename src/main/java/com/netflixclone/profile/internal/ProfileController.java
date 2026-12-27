package com.netflixclone.profile.internal;

import com.netflixclone.identity.SignedInAccount;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The profiles of the signed in account. The account always comes from the access token. */
@RestController
@RequestMapping("/api/v1/profiles")
class ProfileController {

	private final ProfileRepository profiles;
	private final CreateProfile createProfile;

	ProfileController(ProfileRepository profiles, CreateProfile createProfile) {
		this.profiles = profiles;
		this.createProfile = createProfile;
	}

	/** No pages: an account has only a few profiles. */
	@GetMapping
	List<ProfileResponse> listProfiles(@AuthenticationPrincipal Jwt jwt) {
		return profiles.findByAccountIdOrderByCreatedAtAscIdAsc(SignedInAccount.from(jwt).id()).stream()
				.map(ProfileResponse::from)
				.toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ProfileResponse createProfile(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateProfileRequest request) {
		return ProfileResponse.from(createProfile.create(
				SignedInAccount.from(jwt).id(), request.name(), request.isKids(), request.avatar()));
	}
}
