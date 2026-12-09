package com.jobconnect.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.jobconnect.dto.AppInfoResponse;

@Service
public class SystemInfoService {

    private final String appName;
    private final String appVersion;

    public SystemInfoService(
            @Value("${spring.application.name}") String appName,
            @Value("${app.version}") String appVersion) {
        this.appName = appName;
        this.appVersion = appVersion;
    }

    public AppInfoResponse getInfo() {
        return new AppInfoResponse(appName, appVersion, "UP", Instant.now());
    }
}