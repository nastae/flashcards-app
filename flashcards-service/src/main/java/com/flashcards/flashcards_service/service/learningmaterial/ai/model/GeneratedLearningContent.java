package com.flashcards.flashcards_service.service.learningmaterial.ai.model;

import java.util.List;

public record GeneratedLearningContent(
        String summary,
        List<GeneratedFlashcard> flashcards
) {
}
