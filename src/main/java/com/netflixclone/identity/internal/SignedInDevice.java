package com.netflixclone.identity.internal;

import java.util.UUID;

/** A row of the device table. clientDeviceId is the id the client chose for itself. */
record SignedInDevice(UUID id, UUID accountId, UUID clientDeviceId, Platform platform) {
}
