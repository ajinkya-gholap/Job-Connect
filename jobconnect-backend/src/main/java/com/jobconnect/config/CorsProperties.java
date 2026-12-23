package com.jobconnect.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;

@Validated
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(

        // exact origins only, e.g. http://localhost:5173 (no "*": we send cookies)
        @NotEmpty
        List<String> allowedOrigins) {
}
