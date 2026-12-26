package com.netflixclone.identity.internal;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("identity")
record IdentityProperties(
		String jwtSecret,
		@DefaultValue("15m") Duration accessTokenLifetime,
		@DefaultValue("7d") Duration refreshTokenLifetime,
		@DefaultValue("20s") Duration refreshTokenGracePeriod,
		@DefaultValue("15m") Duration verificationCodeLifetime,
		@DefaultValue("30m") Duration resetTokenLifetime,
		@DefaultValue("http://localhost:5173") String webUrl,
		@DefaultValue("netflix-clone@example.com") String mailFrom,
		@DefaultValue Limits limits) {

	/** How often one client address, one email or both together may try within the window. */
	record Limits(
			@DefaultValue("5") int loginsPerAddressAndEmail,
			@DefaultValue("50") int loginsPerAddress,
			@DefaultValue("100") int loginsPerEmail,
			@DefaultValue("15m") Duration loginWindow,
			@DefaultValue("10") int registrationsPerAddress,
			@DefaultValue("1h") Duration registrationWindow,
			@DefaultValue("5") int passwordChangesPerAccount,
			@DefaultValue("5") int verificationMailsPerAccount,
			@DefaultValue("3") int resetMailsPerAddressAndEmail,
			@DefaultValue("20") int resetMailsPerAddress,
			@DefaultValue("10") int resetMailsPerEmail,
			@DefaultValue("1h") Duration mailWindow) {
	}
}
