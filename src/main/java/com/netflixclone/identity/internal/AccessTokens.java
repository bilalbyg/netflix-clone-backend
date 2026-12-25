package com.netflixclone.identity.internal;

import java.time.Instant;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/** Signs the short lived tokens that identify an account and its device. */
@Component
class AccessTokens {

	private final JwtEncoder jwtEncoder;
	private final IdentityProperties properties;

	AccessTokens(JwtEncoder jwtEncoder, IdentityProperties properties) {
		this.jwtEncoder = jwtEncoder;
		this.properties = properties;
	}

	String create(UUID accountId, UUID clientDeviceId, Instant now) {
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("netflix-clone")
				.subject(accountId.toString())
				.claim("device_id", clientDeviceId.toString())
				.issuedAt(now)
				.expiresAt(now.plus(properties.accessTokenLifetime()))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}
}
