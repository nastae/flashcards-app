package com.flashcards.flashcards_service.dto.learningmaterial;

import com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialStatus;

import java.time.OffsetDateTime;

public record LearningMaterialResponse(
        Long id,
        LearningMaterialStatus status,
        String failureReason,

        String summary,
        String title,
        String thumbnailUrl,

        String learningLanguageCode,
        String nativeLanguageCode,

        OffsetDateTime updatedAt,

        long flashcardCount
) {
}
