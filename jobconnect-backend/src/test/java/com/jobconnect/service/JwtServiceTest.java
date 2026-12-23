package com.jobconnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.util.ReflectionTestUtils;

import com.jobconnect.config.JwtConfig;
import com.jobconnect.entity.Role;
import com.jobconnect.entity.User;

class JwtServiceTest {

    private static final String SECRET = "test-secret-that-is-at-least-32-bytes-long";
    private static final String OTHER_SECRET = "another-secret-that-is-also-32-bytes-long";

    @Test
    void generatedToken_hasExpectedClaimsAndLifetime() {
        String token = generateToken(SECRET, "jobconnect");

        runner(SECRET, "jobconnect").run(context -> {
            Jwt jwt = context.getBean(JwtDecoder.class).decode(token);
            assertEquals("42", jwt.getSubject());
            assertEquals("jobconnect", jwt.getClaimAsString("iss"));
            assertEquals("RECRUITER", jwt.getClaimAsString("role"));
            assertEquals(Duration.ofMinutes(15), Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()));
            assertEquals(900, context.getBean(JwtService.class).accessTokenSeconds());
        });
    }

    @Test
    void tokenSignedWithAnotherSecret_isRejected() {
        assertRejected(generateToken(OTHER_SECRET, "jobconnect"));
    }

    @Test
    void tokenFromAnotherIssuer_isRejected() {
        assertRejected(generateToken(SECRET, "someone-else"));
    }

    private static void assertRejected(String token) {
        runner(SECRET, "jobconnect").run(context -> {
            JwtDecoder decoder = context.getBean(JwtDecoder.class);
            assertThrows(JwtException.class, () -> decoder.decode(token));
        });
    }

    private static String generateToken(String secret, String issuer) {
        User user = new User("Asha Patil", "asha@example.com", "HASHED", Role.RECRUITER);
        ReflectionTestUtils.setField(user, "id", 42L);
        String[] token = new String[1];
        runner(secret, issuer).run(context ->
                token[0] = context.getBean(JwtService.class).generateAccessToken(user));
        return token[0];
    }

    private static ApplicationContextRunner runner(String secret, String issuer) {
        return new ApplicationContextRunner()
                .withUserConfiguration(JwtConfig.class, JwtService.class)
                .withPropertyValues(
                        "app.jwt.secret=" + secret,
                        "app.jwt.issuer=" + issuer,
                        "app.jwt.access-token-minutes=15",
                        // JwtConfig also registers RefreshTokenProperties, which needs days > 0
                        "app.refresh-token.days=7");
    }
}
