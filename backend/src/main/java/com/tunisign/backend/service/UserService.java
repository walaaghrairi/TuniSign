package com.tunisign.backend.service;

import com.tunisign.backend.dto.RegisterRequest;
import com.tunisign.backend.dto.UserResponse;
import com.tunisign.backend.entity.Role;
import com.tunisign.backend.entity.User;
import com.tunisign.backend.exception.ResourceAlreadyExistsException;
import com.tunisign.backend.exception.ResourceNotFoundException;
import com.tunisign.backend.repository.UserRepository;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException("A user with email '" + email + "' already exists");
        }

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);

        try {
            return toResponse(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            // The database unique constraint also protects against concurrent registrations.
            throw new ResourceAlreadyExistsException("A user with email '" + email + "' already exists");
        }
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User with email '" + normalizedEmail + "' was not found"));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
