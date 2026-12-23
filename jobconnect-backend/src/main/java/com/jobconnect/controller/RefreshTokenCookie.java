package com.jobconnect.controller;

import java.time.Duration;
import java.time.Instant;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import com.jobconnect.config.RefreshTokenProperties;
import com.jobconnect.service.IssuedRefreshToken;

/** Builds the refresh token cookie. JavaScript cannot read it (HttpOnly). */
@Component
public class RefreshTokenCookie {

    public static final String NAME = "refresh_token";

    // the browser sends the cookie only to the auth endpoints, not to every API call
    private static final String PATH = "/api/v1/auth";

    private final RefreshTokenProperties properties;

    public RefreshTokenCookie(RefreshTokenProperties properties) {
        this.properties = properties;
    }

    public ResponseCookie create(IssuedRefreshToken token) {
        Duration remaining = Duration.between(Instant.now(), token.expiresAt());
        return base(token.value())
                .maxAge(remaining.isNegative() ? Duration.ZERO : remaining)
                .build();
    }

    /** Max-Age=0 tells the browser to delete the cookie. */
    public ResponseCookie clear() {
        return base("").maxAge(Duration.ZERO).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(properties.cookieSecure())
                .sameSite("Strict")
                .path(PATH);
    }
}
