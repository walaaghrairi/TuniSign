package com.tunisign.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LessonRequest(
        @NotBlank(message = "Lesson title is required")
        @Size(max = 150, message = "Lesson title must not exceed 150 characters")
        String title,
        String description,
        @NotNull(message = "Category id is required")
        Long categoryId) {
}
