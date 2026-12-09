package com.jobconnect.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobconnect.dto.AppInfoResponse;
import com.jobconnect.service.SystemInfoService;

@RestController
@RequestMapping("/api/v1/system")
public class SystemController {

    private final SystemInfoService systemInfoService;

    public SystemController(SystemInfoService systemInfoService) {
        this.systemInfoService = systemInfoService;
    }

    @GetMapping("/info")
    public AppInfoResponse info() {
        return systemInfoService.getInfo();
    }
}