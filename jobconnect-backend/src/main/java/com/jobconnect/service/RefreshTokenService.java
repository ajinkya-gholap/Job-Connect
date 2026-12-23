package com.jobconnect.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobconnect.config.RefreshTokenProperties;
import com.jobconnect.entity.RefreshToken;
import com.jobconnect.entity.User;
import com.jobconnect.exception.InvalidRefreshTokenException;
import com.jobconnect.repository.RefreshTokenRepository;

@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, RefreshTokenProperties properties) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.properties = properties;
    }

    /** The user and the new token after a successful rotation. */
    public record Rotation(User user, IssuedRefreshToken refreshToken) {
    }

    @Transactional
    public IssuedRefreshToken create(User user) {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        Instant expiresAt = Instant.now().plus(Duration.ofDays(properties.days()));
        refreshTokenRepository.save(new RefreshToken(user, hash(rawToken), expiresAt));
        return new IssuedRefreshToken(rawToken, expiresAt);
    }

    /**
     * Swaps a valid refresh token for a new one. The old token can never be used again.
     * noRollbackFor: when a revoked token is re-used we revoke all sessions AND throw;
     * without it, the exception would roll that revocation back.
     */
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public Rotation rotate(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }

        RefreshToken current = refreshTokenRepository.findByTokenHashWithUser(hash(rawToken))
                .orElseThrow(InvalidRefreshTokenException::new);
        User user = current.getUser();
        Instant now = Instant.now();

        if (current.isRevoked()) {
            // A rotated token came back: either the client has a bug or the token was stolen.
            // We cannot tell who is the real user, so end every session of this account.
            refreshTokenRepository.revokeAllForUser(user.getId(), now);
            throw new InvalidRefreshTokenException();
        }
        if (current.isExpired(now) || !user.isEnabled()) {
            throw new InvalidRefreshTokenException();
        }

        current.revoke(now); // saved at commit by dirty checking
        return new Rotation(user, create(user));
    }

    /** Logout. A missing or unknown token is ignored: the user is logged out either way. */
    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHashWithUser(hash(rawToken))
                .ifPresent(token -> token.revoke(Instant.now()));
    }

    /** SHA-256 as 64 lowercase hex characters. */
    static String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
