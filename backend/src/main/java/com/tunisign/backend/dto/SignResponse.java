package com.tunisign.backend.dto;

import com.tunisign.backend.entity.Difficulty;
import java.time.LocalDateTime;

public record SignResponse(
        Long id,
        String word,
        String description,
        String imageUrl,
        String videoUrl,
        Difficulty difficulty,
        String modelLabel,
        LocalDateTime createdAt,
        Long lessonId,
        String lessonTitle) {
}
