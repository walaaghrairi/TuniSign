package com.tunisign.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;

public record UserProgressRequest(
        @NotNull(message = "Completed status is required")
        Boolean completed,
        @PositiveOrZero(message = "Best score must be zero or greater")
        Double bestScore,
        @PastOrPresent(message = "Last practiced time cannot be in the future")
        LocalDateTime lastPracticedAt,
        @NotNull(message = "User id is required")
        Long userId,
        @NotNull(message = "Sign id is required")
        Long signId) {
}
