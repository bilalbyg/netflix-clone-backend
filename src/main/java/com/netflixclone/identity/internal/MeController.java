package com.netflixclone.identity.internal;

import com.netflixclone.identity.SignedInAccount;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** What a signed in user does with the own account. The account always comes from the access token. */
@RestController
@RequestMapping("/api/v1/me")
class MeController {

	private final AccountRepository accounts;
	private final VerifyEmail verifyEmail;
	private final ChangePassword changePassword;
	private final EndAccountSessions endAccountSessions;
	private final RequestLimits limits;

	MeController(AccountRepository accounts, VerifyEmail verifyEmail, ChangePassword changePassword,
			EndAccountSessions endAccountSessions, RequestLimits limits) {
		this.accounts = accounts;
		this.verifyEmail = verifyEmail;
		this.changePassword = changePassword;
		this.endAccountSessions = endAccountSessions;
		this.limits = limits;
	}

	@GetMapping
	AccountResponse me(@AuthenticationPrincipal Jwt jwt) {
		return AccountResponse.from(account(jwt));
	}

	/** The access token still says "not verified" afterwards; the client refreshes to get a new one. */
	@PostMapping("/email-verification")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void verifyEmail(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody VerificationCodeRequest request) {
		Account account = account(jwt);
		if (account.isEmailVerified()) {
			return;
		}
		switch (verifyEmail.verify(account.getId(), request.code())) {
			case VERIFIED -> { }
			case WRONG_CODE -> throw new WrongVerificationCodeException();
			case CODE_EXPIRED -> throw new VerificationCodeExpiredException();
		}
	}

	@PostMapping("/email-verification/code")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void sendNewCode(@AuthenticationPrincipal Jwt jwt, Locale locale) {
		Account account = account(jwt);
		if (account.isEmailVerified()) {
			throw new EmailAlreadyVerifiedException();
		}
		limits.checkVerificationMail(account.getId());
		verifyEmail.sendCode(account, locale);
	}

	@PostMapping("/password")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void changePassword(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ChangePasswordRequest request) {
		changePassword.change(accountId(jwt), UUID.fromString(jwt.getClaimAsString(AccessTokens.DEVICE_ID)),
				request.currentPassword(), request.newPassword());
	}

	/** Signs out on every device, this one too. */
	@DeleteMapping("/sessions")
	ResponseEntity<Void> endSessions(@AuthenticationPrincipal Jwt jwt) {
		endAccountSessions.endAll(accountId(jwt));
		return ResponseEntity.noContent()
				.header(HttpHeaders.SET_COOKIE, RefreshCookies.expired().toString())
				.build();
	}

	/** The token outlives a deleted account by a few minutes. */
	private Account account(Jwt jwt) {
		return accounts.findById(accountId(jwt)).orElseThrow(NotSignedInException::new);
	}

	private static UUID accountId(Jwt jwt) {
		return SignedInAccount.from(jwt).id();
	}
}
