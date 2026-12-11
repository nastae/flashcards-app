package com.flashcards.flashcards_service.service.learningmaterial.ai.port;

import com.flashcards.flashcards_service.service.learningmaterial.ai.model.GeneratedLearningContent;

public interface LearningContentGenerator {

    GeneratedLearningContent generate(
            String youtubeUrl,
            String learningLanguage,
            String nativeLanguage
    );
}
