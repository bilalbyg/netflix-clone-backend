package com.netflixclone.identity.internal;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AuthController.PATH)
class AuthController {

	static final String PATH = "/api/v1/auth";

	private final RegisterAccount registerAccount;
	private final VerifyCredentials verifyCredentials;
	private final StartSession startSession;
	private final IdentityProperties properties;

	AuthController(RegisterAccount registerAccount, VerifyCredentials verifyCredentials, StartSession startSession,
			IdentityProperties properties) {
		this.registerAccount = registerAccount;
		this.verifyCredentials = verifyCredentials;
		this.startSession = startSession;
		this.properties = properties;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	ResponseEntity<SessionResponse> register(@Valid @RequestBody RegisterRequest request) {
		Account account = registerAccount.register(request.email(), request.password());
		return respond(HttpStatus.CREATED, startSession.start(account, request.device()));
	}

	@PostMapping("/login")
	ResponseEntity<SessionResponse> login(@Valid @RequestBody LoginRequest request) {
		Account account = verifyCredentials.verify(request.email(), request.password());
		return respond(HttpStatus.OK, startSession.start(account, request.device()));
	}

	private ResponseEntity<SessionResponse> respond(HttpStatus status, Session session) {
		boolean web = session.platform() == Platform.WEB;
		ResponseEntity.BodyBuilder response = ResponseEntity.status(status);
		if (web) {
			response.header(HttpHeaders.SET_COOKIE, refreshCookie(session.refreshToken()).toString());
		}
		Account account = session.account();
		return response.header(HttpHeaders.CACHE_CONTROL, "no-store").body(new SessionResponse(
				new AccountResponse(account.getId(), account.getEmail()),
				session.accessToken(),
				properties.accessTokenLifetime().toSeconds(),
				web ? null : session.refreshToken()));
	}

	/** Scripts cannot read it, other sites cannot send it, and only the auth endpoints receive it. */
	private ResponseCookie refreshCookie(String token) {
		return ResponseCookie.from("refresh_token", token)
				.httpOnly(true)
				.secure(true)
				.sameSite("Strict")
				.path(PATH)
				.maxAge(properties.refreshTokenLifetime())
				.build();
	}
}
