package com.netflixclone.identity.internal;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Clock;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync
@EnableConfigurationProperties(IdentityProperties.class)
class IdentityConfiguration {

	private static final Logger log = LoggerFactory.getLogger(IdentityConfiguration.class);
	private static final int KEY_BYTES = 32;

	@Bean
	RequestLimits requestLimits(IdentityProperties properties) {
		return new RequestLimits(properties.limits(), Clock.systemUTC());
	}

	@Bean
	SecretKey jwtKey(IdentityProperties properties) {
		return new SecretKeySpec(keyBytes(properties.jwtSecret()), "HmacSHA256");
	}

	@Bean
	JwtEncoder jwtEncoder(SecretKey jwtKey) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
	}

	private static byte[] keyBytes(String secret) {
		if (secret == null || secret.isBlank()) {
			// No default secret in the repository: anyone could sign tokens with it.
			log.warn("identity.jwt-secret is not set, using a random key. Access tokens end when the app restarts.");
			byte[] random = new byte[KEY_BYTES];
			new SecureRandom().nextBytes(random);
			return random;
		}
		byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
		if (bytes.length < KEY_BYTES) {
			throw new IllegalStateException("identity.jwt-secret must be at least " + KEY_BYTES + " bytes");
		}
		return bytes;
	}
}
