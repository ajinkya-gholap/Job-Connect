package com.jobconnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.jobconnect.config.RefreshTokenProperties;
import com.jobconnect.entity.RefreshToken;
import com.jobconnect.entity.Role;
import com.jobconnect.entity.User;
import com.jobconnect.exception.InvalidRefreshTokenException;
import com.jobconnect.repository.RefreshTokenRepository;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    private static final String RAW_TOKEN = "old-raw-token";

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private RefreshTokenService refreshTokenService;
    private User user;

    @BeforeEach
    void setUp() {
        refreshTokenService = new RefreshTokenService(refreshTokenRepository, new RefreshTokenProperties(7, false));
        user = new User("Asha Patil", "asha@example.com", "HASHED", Role.CANDIDATE);
        // the id is normally set by the database
        ReflectionTestUtils.setField(user, "id", 42L);
    }

    @Test
    void create_storesOnlyTheHashOfTheToken() {
        IssuedRefreshToken issued = refreshTokenService.create(user);

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        RefreshToken saved = captor.getValue();

        assertEquals(sha256(issued.value()), saved.getTokenHash());
        assertNotEquals(issued.value(), saved.getTokenHash());
        assertEquals(64, saved.getTokenHash().length());
        assertEquals(43, issued.value().length()); // 32 bytes in Base64URL without padding
        assertSame(user, saved.getUser());
        Duration lifetime = Duration.between(Instant.now(), saved.getExpiresAt());
        assertTrue(lifetime.compareTo(Duration.ofDays(7).minusMinutes(1)) > 0);
    }

    @Test
    void rotate_withValidToken_revokesOldAndIssuesNew() {
        RefreshToken current = storedToken(Instant.now().plus(Duration.ofDays(1)));

        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(RAW_TOKEN);

        assertNotNull(current.getRevokedAt());
        assertSame(user, rotation.user());
        assertNotEquals(RAW_TOKEN, rotation.refreshToken().value());

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        assertEquals(sha256(rotation.refreshToken().value()), captor.getValue().getTokenHash());
    }

    @Test
    void rotate_withAlreadyRevokedToken_revokesAllSessionsAndThrows() {
        RefreshToken current = storedToken(Instant.now().plus(Duration.ofDays(1)));
        current.revoke(Instant.now().minusSeconds(60));

        assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.rotate(RAW_TOKEN));

        verify(refreshTokenRepository).revokeAllForUser(eq(42L), any(Instant.class));
        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void rotate_withExpiredToken_throwsAndSavesNothing() {
        RefreshToken current = storedToken(Instant.now().minusSeconds(1));

        assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.rotate(RAW_TOKEN));

        assertNull(current.getRevokedAt());
        verify(refreshTokenRepository, never()).save(any());
        verify(refreshTokenRepository, never()).revokeAllForUser(anyLong(), any());
    }

    @Test
    void rotate_whenUserIsDisabled_throwsAndSavesNothing() {
        storedToken(Instant.now().plus(Duration.ofDays(1)));
        user.setEnabled(false);

        assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.rotate(RAW_TOKEN));

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void rotate_withUnknownToken_throws() {
        when(refreshTokenRepository.findByTokenHashWithUser(sha256("unknown"))).thenReturn(Optional.empty());

        assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.rotate("unknown"));

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void rotate_withNullToken_throwsWithoutTouchingTheRepository() {
        assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.rotate(null));

        verifyNoInteractions(refreshTokenRepository);
    }

    @Test
    void revoke_marksTheTokenAsRevoked() {
        RefreshToken current = storedToken(Instant.now().plus(Duration.ofDays(1)));

        refreshTokenService.revoke(RAW_TOKEN);

        assertNotNull(current.getRevokedAt());
    }

    @Test
    void revoke_withNullToken_isIgnored() {
        refreshTokenService.revoke(null);

        verifyNoInteractions(refreshTokenRepository);
    }

    /** Puts a token for RAW_TOKEN "in the database" (the mocked repository). */
    private RefreshToken storedToken(Instant expiresAt) {
        RefreshToken token = new RefreshToken(user, sha256(RAW_TOKEN), expiresAt);
        when(refreshTokenRepository.findByTokenHashWithUser(sha256(RAW_TOKEN))).thenReturn(Optional.of(token));
        return token;
    }

    // computed here on purpose, not with the service's own helper, so the test checks the real algorithm
    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
