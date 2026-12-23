package com.jobconnect.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobconnect.dto.UserResponse;
import com.jobconnect.entity.User;
import com.jobconnect.exception.UserNotFoundException;
import com.jobconnect.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Disabled accounts count as not found, even if their token has not expired yet. */
    @Transactional(readOnly = true)
    public UserResponse getActiveUser(Long id) {
        return userRepository.findById(id)
                .filter(User::isEnabled)
                .map(UserResponse::from)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
