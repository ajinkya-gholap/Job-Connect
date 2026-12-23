package com.jobconnect.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TEMPORARY (Day 8): lets us check the role rules in SecurityConfig by hand.
 * Delete this class on Day 9.
 */
@RestController
@RequestMapping("/api/v1")
public class AccessDemoController {

    public record PingResponse(String area, String message) {
    }

    @GetMapping("/candidate/ping")
    public PingResponse candidate() {
        return new PingResponse("candidate", "pong");
    }

    @GetMapping("/recruiter/ping")
    public PingResponse recruiter() {
        return new PingResponse("recruiter", "pong");
    }

    @GetMapping("/admin/ping")
    public PingResponse admin() {
        return new PingResponse("admin", "pong");
    }
}
