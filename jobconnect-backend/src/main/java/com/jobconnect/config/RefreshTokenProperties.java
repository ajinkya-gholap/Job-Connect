package com.jobconnect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Positive;

@Validated
@ConfigurationProperties(prefix = "app.refresh-token")
public record RefreshTokenProperties(

        // how long a refresh token (and so a login session) stays valid
        @Positive
        long days,

        // true in production (HTTPS only); false in dev because localhost runs on plain HTTP
        boolean cookieSecure) {
}
