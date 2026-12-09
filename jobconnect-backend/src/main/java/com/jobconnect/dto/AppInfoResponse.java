package com.jobconnect.dto;

import java.time.Instant;

public record AppInfoResponse(
        String name,
        String version,
        String status,
        Instant serverTime) {
}