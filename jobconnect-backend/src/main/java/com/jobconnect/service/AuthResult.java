package com.jobconnect.service;

import com.jobconnect.dto.LoginResponse;

/**
 * What login and refresh produce: the JSON body, plus the refresh token
 * that the controller puts in a cookie (never in the body).
 */
public record AuthResult(LoginResponse loginResponse, IssuedRefreshToken refreshToken) {
}
