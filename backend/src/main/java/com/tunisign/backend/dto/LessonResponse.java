package com.tunisign.backend.dto;

import java.time.LocalDateTime;

public record LessonResponse(
        Long id,
        String title,
        String description,
        LocalDateTime createdAt,
        Long categoryId,
        String categoryName) {
}
