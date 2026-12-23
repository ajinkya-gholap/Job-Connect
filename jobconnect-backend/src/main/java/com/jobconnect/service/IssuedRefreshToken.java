package com.jobconnect.service;

import java.time.Instant;

/** A freshly created refresh token. The raw value exists only here, on its way to the cookie. */
public record IssuedRefreshToken(String value, Instant expiresAt) {

    @Override
    public String toString() {
        return "IssuedRefreshToken[expiresAt=" + expiresAt + "]";
    }
}
