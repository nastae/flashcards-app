package com.flashcards.flashcards_service.service.learningmaterial;

import com.flashcards.flashcards_service.service.learningmaterial.ai.model.GeneratedLearningContent;
import com.flashcards.flashcards_service.service.learningmaterial.ai.port.LearningContentGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LearningMaterialService {

    private final LearningContentGenerator contentGenerator;
    private final GeneratedLearningContentValidator contentValidator;

    public GeneratedLearningContent generateLearningContent(
            String youtubeUrl,
            String learningLanguage,
            String nativeLanguage
    ) {
        GeneratedLearningContent content = contentGenerator.generate(youtubeUrl, learningLanguage, nativeLanguage);

        contentValidator.validate(content);

        return content;
    }
}
