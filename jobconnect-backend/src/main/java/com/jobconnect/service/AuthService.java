package com.jobconnect.service;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobconnect.dto.LoginRequest;
import com.jobconnect.dto.LoginResponse;
import com.jobconnect.dto.RegisterRequest;
import com.jobconnect.dto.UserResponse;
import com.jobconnect.entity.Role;
import com.jobconnect.entity.User;
import com.jobconnect.exception.EmailAlreadyExistsException;
import com.jobconnect.exception.InvalidCredentialsException;
import com.jobconnect.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final String dummyHash;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.dummyHash = passwordEncoder.encode("dummy-password");
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        User user = new User(
                request.fullName().trim(),
                email,
                passwordEncoder.encode(request.password()),
                Role.valueOf(request.role().name()));
        if (request.phone() != null) {
            user.setPhone(request.phone().trim());
        }

        try {
            return UserResponse.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            // two requests with the same email at the same moment: the unique key wins
            throw new EmailAlreadyExistsException(email);
        }
    }

    // Not readOnly any more: login now writes a refresh_tokens row.
    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email())).orElse(null);

        // always run the hash check, so response time does not reveal which emails are registered
        String hash = user != null ? user.getPasswordHash() : dummyHash;
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

        if (user == null || !passwordMatches || !user.isEnabled()) {
            throw new InvalidCredentialsException();
        }

        return new AuthResult(loginResponse(user), refreshTokenService.create(user));
    }

    // Deliberately NOT @Transactional: if it were, an InvalidRefreshTokenException passing through
    // this method would roll back the "revoke all sessions" step done inside rotate().
    public AuthResult refresh(String rawRefreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(rawRefreshToken);
        return new AuthResult(loginResponse(rotation.user()), rotation.refreshToken());
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private LoginResponse loginResponse(User user) {
        return new LoginResponse(
                jwtService.generateAccessToken(user),
                "Bearer",
                jwtService.accessTokenSeconds(),
                UserResponse.from(user));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
