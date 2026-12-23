package com.jobconnect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(

        // HS256 needs a key of at least 256 bits (32 bytes)
        @NotNull
        @Size(min = 32, message = "must be at least 32 characters")
        String secret,

        @NotBlank
        String issuer,

        @Positive
        long accessTokenMinutes) {

    @Override
    public String toString() {
        return "JwtProperties[issuer=" + issuer + ", accessTokenMinutes=" + accessTokenMinutes + "]";
    }
}
