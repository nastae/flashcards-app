package com.flashcards.flashcards_service.dto.learningmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateLearningMaterialRequest(
        @NotBlank @Size(max = 2048) String youtubeUrl,
        @NotBlank String nativeLanguageCode,
        @NotBlank String learningLanguageCode
) {
}
