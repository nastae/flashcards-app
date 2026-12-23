package com.flashcards.flashcards_service.dto.learningmaterial;

import com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialStatus;

public record LearningMaterialResponse(
        Long id,
        LearningMaterialStatus status,

        String title,

        String learningLanguageCode,
        String nativeLanguageCode
) {
}
