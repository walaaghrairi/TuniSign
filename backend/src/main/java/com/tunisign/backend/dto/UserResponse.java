package com.tunisign.backend.dto;

import com.tunisign.backend.entity.Role;
import java.time.LocalDateTime;

/** Safe representation of a user returned by the API; it never contains a password. */
public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Role role,
        LocalDateTime createdAt) {
}
