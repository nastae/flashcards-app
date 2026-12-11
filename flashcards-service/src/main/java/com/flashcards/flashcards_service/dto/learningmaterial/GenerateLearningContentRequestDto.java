package com.flashcards.flashcards_service.dto.learningmaterial;

public record GenerateLearningContentRequestDto(
        String youtubeUrl,
        String nativeLanguage,
        String learningLanguage
) {
}
