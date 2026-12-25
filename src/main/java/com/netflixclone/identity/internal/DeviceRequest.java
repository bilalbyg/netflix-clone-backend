package com.netflixclone.identity.internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** The device a session belongs to. The client creates the id once and keeps it. */
record DeviceRequest(
		@NotNull UUID deviceId,
		@NotNull Platform platform,
		@NotBlank @Size(max = 50) String appVersion) {
}
