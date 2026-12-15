package com.flashcards.flashcards_service.service.learningmaterial.model;

public record LearningMaterialGenerationData(
        Long learningMaterialId,
        String youtubeUrl,
        String nativeLanguageCode,
        String learningLanguageCode
) {
}
