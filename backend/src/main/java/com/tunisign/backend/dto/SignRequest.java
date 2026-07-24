package com.tunisign.backend.dto;

import com.tunisign.backend.entity.Difficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SignRequest(
        @NotBlank(message = "Sign word is required")
        @Size(max = 100, message = "Sign word must not exceed 100 characters")
        String word,
        String description,
        String imageUrl,
        String videoUrl,
        Difficulty difficulty,
        @NotBlank(message = "Model label is required")
        String modelLabel,
        @NotNull(message = "Lesson id is required")
        Long lessonId) {
}
