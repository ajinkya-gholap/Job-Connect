package com.jobconnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

import com.jobconnect.dto.AppInfoResponse;

class SystemInfoServiceTest {

    @Test
    void getInfo_returnsConfiguredNameVersionAndUpStatus() {
        SystemInfoService service = new SystemInfoService("jobconnect-backend", "0.1.0");

        AppInfoResponse response = service.getInfo();

        assertEquals("jobconnect-backend", response.name());
        assertEquals("0.1.0", response.version());
        assertEquals("UP", response.status());
        assertNotNull(response.serverTime());
    }
}