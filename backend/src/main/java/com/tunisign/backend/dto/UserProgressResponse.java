package com.tunisign.backend.dto;

import java.time.LocalDateTime;

public record UserProgressResponse(
        Long id,
        boolean completed,
        Double bestScore,
        LocalDateTime lastPracticedAt,
        Long userId,
        String userEmail,
        Long signId,
        String signWord) {
}
