package com.jobconnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.jobconnect.dto.RegisterRequest;
import com.jobconnect.dto.RegistrationRole;
import com.jobconnect.dto.UserResponse;
import com.jobconnect.entity.Role;
import com.jobconnect.entity.User;
import com.jobconnect.exception.EmailAlreadyExistsException;
import com.jobconnect.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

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
        verifyNoInteractions(passwordEncoder);
    }
}