package com.netflixclone.identity.internal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AuthController.PATH)
class AuthController {

	static final String PATH = "/api/v1/auth";
	private static final String REFRESH_COOKIE = "refresh_token";

	private final SignUp signUp;
	private final VerifyCredentials verifyCredentials;
	private final StartSession startSession;
	private final RefreshSession refreshSession;
	private final EndSession endSession;
	private final RequestLimits limits;
	private final IdentityProperties properties;

	AuthController(SignUp signUp, VerifyCredentials verifyCredentials, StartSession startSession,
			RefreshSession refreshSession, EndSession endSession, RequestLimits limits,
			IdentityProperties properties) {
		this.signUp = signUp;
		this.verifyCredentials = verifyCredentials;
		this.startSession = startSession;
		this.refreshSession = refreshSession;
		this.endSession = endSession;
		this.limits = limits;
		this.properties = properties;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	ResponseEntity<SessionResponse> register(@Valid @RequestBody RegisterRequest request,
			@CookieValue(name = REFRESH_COOKIE, required = false) String replacedCookie, HttpServletRequest http) {
		limits.checkRegistration(http.getRemoteAddr());
		Session session = signUp.signUp(request);
		endReplacedSession(replacedCookie);
		return respond(HttpStatus.CREATED, session);
	}

	@PostMapping("/login")
	ResponseEntity<SessionResponse> login(@Valid @RequestBody LoginRequest request,
			@CookieValue(name = REFRESH_COOKIE, required = false) String replacedCookie, HttpServletRequest http) {
		Account account = verifyCredentials.verify(request.email(), request.password(), http.getRemoteAddr());
		Session session = startSession.start(account, request.device());
		endReplacedSession(replacedCookie);
		return respond(HttpStatus.OK, session);
	}

	/**
	 * The browser loses its old cookie, for example when another account signs in, so that session
	 * must not stay open. If the old session was on the same device, the new one already ended it and
	 * the token is unknown here.
	 * <p>
	 * Runs after the transaction of the new session. Each transaction locks one device row only, so two
	 * sign ins that end the session of each other cannot deadlock.
	 */
	private void endReplacedSession(String replacedCookie) {
		if (replacedCookie != null) {
			endSession.end(replacedCookie);
		}
	}

	@PostMapping("/refresh")
	ResponseEntity<SessionResponse> refresh(@CookieValue(name = REFRESH_COOKIE, required = false) String cookieToken,
			@RequestBody(required = false) RefreshTokenRequest request) {
		Optional<Session> session = refreshToken(cookieToken, request).flatMap(refreshSession::refresh);
		if (session.isEmpty()) {
			InvalidRefreshTokenException refused = new InvalidRefreshTokenException();
			if (cookieToken != null) {
				refused.getHeaders().add(HttpHeaders.SET_COOKIE, expiredRefreshCookie().toString());
			}
			throw refused;
		}
		return respond(HttpStatus.OK, session.get());
	}

	/** Always answers the same, so it does not reveal whether a token was valid. */
	@PostMapping("/logout")
	ResponseEntity<Void> logout(@CookieValue(name = REFRESH_COOKIE, required = false) String cookieToken,
			@RequestBody(required = false) RefreshTokenRequest request) {
		refreshToken(cookieToken, request).ifPresent(endSession::end);
		return ResponseEntity.noContent()
				.header(HttpHeaders.SET_COOKIE, expiredRefreshCookie().toString())
				.build();
	}

	private static Optional<String> refreshToken(String cookieToken, RefreshTokenRequest request) {
		String bodyToken = request == null ? null : request.refreshToken();
		return Optional.ofNullable(cookieToken != null ? cookieToken : bodyToken);
	}

	private ResponseEntity<SessionResponse> respond(HttpStatus status, Session session) {
		boolean web = session.platform() == Platform.WEB;
		ResponseEntity.BodyBuilder response = ResponseEntity.status(status);
		if (web) {
			ResponseCookie cookie = refreshCookie(session.refreshToken(), properties.refreshTokenLifetime());
			response.header(HttpHeaders.SET_COOKIE, cookie.toString());
		}
		Account account = session.account();
		return response.header(HttpHeaders.CACHE_CONTROL, "no-store").body(new SessionResponse(
				new AccountResponse(account.getId(), account.getEmail()),
				session.accessToken(),
				properties.accessTokenLifetime().toSeconds(),
				web ? null : session.refreshToken()));
	}

	private ResponseCookie expiredRefreshCookie() {
		return refreshCookie("", Duration.ZERO);
	}

	/** Scripts cannot read it, other sites cannot send it, and only the auth endpoints receive it. */
	private ResponseCookie refreshCookie(String token, Duration maxAge) {
		return ResponseCookie.from(REFRESH_COOKIE, token)
				.httpOnly(true)
				.secure(true)
				.sameSite("Strict")
				.path(PATH)
				.maxAge(maxAge)
				.build();
	}
}
