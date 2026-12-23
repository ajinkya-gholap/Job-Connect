package com.jobconnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.jobconnect.dto.LoginRequest;
import com.jobconnect.dto.LoginResponse;
import com.jobconnect.dto.RegisterRequest;
import com.jobconnect.dto.RegistrationRole;
import com.jobconnect.dto.UserResponse;
import com.jobconnect.entity.Role;
import com.jobconnect.entity.User;
import com.jobconnect.exception.EmailAlreadyExistsException;
import com.jobconnect.exception.InvalidCredentialsException;
import com.jobconnect.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode("dummy-password")).thenReturn("DUMMY");
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void register_savesUserWithHashedPasswordAndNormalizedEmail() {
        RegisterRequest request = new RegisterRequest(
                "Asha Patil", "  Asha@Example.com ", null, "Passw0rd123", RegistrationRole.CANDIDATE);
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Passw0rd123")).thenReturn("HASHED");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(captor.capture());
        User saved = captor.getValue();
        assertEquals("HASHED", saved.getPasswordHash());
        assertEquals("asha@example.com", saved.getEmail());
        assertEquals(Role.CANDIDATE, saved.getRole());
        assertEquals("asha@example.com", response.email());
    }

    @Test
    void register_whenEmailExists_throwsAndDoesNotSave() {
        RegisterRequest request = new RegisterRequest(
                "Asha Patil", "asha@example.com", null, "Passw0rd123", RegistrationRole.RECRUITER);
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(request));

        verify(userRepository, never()).saveAndFlush(any());
        verify(passwordEncoder, never()).encode("Passw0rd123");
    }

    @Test
    void login_withCorrectPassword_returnsToken() {
        User user = existingUser();
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Passw0rd123", "HASHED")).thenReturn(true);
        when(jwtService.generateAccessToken(user)).thenReturn("TOKEN");
        when(jwtService.accessTokenSeconds()).thenReturn(900L);

        LoginResponse response = authService.login(new LoginRequest(" Asha@Example.com ", "Passw0rd123"));

        assertEquals("TOKEN", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900L, response.expiresIn());
        assertEquals("asha@example.com", response.user().email());
    }

    @Test
    void login_withWrongPassword_throws() {
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(existingUser()));
        when(passwordEncoder.matches("wrong", "HASHED")).thenReturn(false);

        assertLoginFails("wrong");
    }

    @Test
    void login_withUnknownEmail_stillChecksAHashAndThrows() {
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.empty());

        assertLoginFails("Passw0rd123");

        verify(passwordEncoder).matches("Passw0rd123", "DUMMY");
    }

    @Test
    void login_whenAccountDisabled_throws() {
        User user = existingUser();
        user.setEnabled(false);
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Passw0rd123", "HASHED")).thenReturn(true);

        assertLoginFails("Passw0rd123");
    }

    private void assertLoginFails(String password) {
        LoginRequest request = new LoginRequest("asha@example.com", password);
        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
        verifyNoInteractions(jwtService);
    }

    private static User existingUser() {
        return new User("Asha Patil", "asha@example.com", "HASHED", Role.CANDIDATE);
    }
}
