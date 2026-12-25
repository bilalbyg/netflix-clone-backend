package com.netflixclone.identity.internal;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("identity")
record IdentityProperties(
		String jwtSecret,
		@DefaultValue("15m") Duration accessTokenLifetime,
		@DefaultValue("7d") Duration refreshTokenLifetime,
		@DefaultValue("20s") Duration refreshTokenGracePeriod) {
}
