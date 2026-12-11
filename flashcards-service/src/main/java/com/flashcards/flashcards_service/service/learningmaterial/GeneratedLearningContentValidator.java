package com.flashcards.flashcards_service.service.learningmaterial;

import com.flashcards.flashcards_service.service.learningmaterial.ai.model.GeneratedFlashcard;
import com.flashcards.flashcards_service.service.learningmaterial.ai.model.GeneratedLearningContent;
import com.flashcards.flashcards_service.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Component
@Slf4j
public class GeneratedLearningContentValidator {

    public void validate(GeneratedLearningContent content) {
        if (content == null) {
            log.error("Content is null");

            throw new IllegalStateException(
                    "Content must be not null"
            );
        }

        if (content.summary() == null ||
                content.summary().isBlank()) {
            log.error("Generated summary is empty. Summary: {}", content.summary());

            throw new IllegalStateException(
                    "Generated summary is empty"
            );
        }

        if (content.flashcards() == null ||
                content.flashcards().size() != 10) {
            log.error("Exactly 10 flashcards must be generated. Flashcards: {}", content.flashcards());

            throw new IllegalStateException(
                    "Exactly 10 flashcards must be generated"
            );
        }

        Set<String> uniqueLearningWords = new HashSet<>();

        for (GeneratedFlashcard card : content.flashcards()) {

            if (card == null ||
                    StringUtils.isBlank(card.learningWord()) ||
                    StringUtils.isBlank(card.nativeWord()) ||
                    StringUtils.isBlank(card.definition())) {
                log.error("Generated flashcard contains only empty fields. Flashcard: {}", card);

                throw new IllegalStateException(
                        "Generated flashcard contains only empty fields"
                );
            }

            String normalizedLearningWord = card.learningWord()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            if (!uniqueLearningWords.add(normalizedLearningWord)) {
                log.error("Duplicate learning words generated. Normalized learning word: {}", normalizedLearningWord);

                throw new IllegalStateException(
                        "Duplicate learning words generated"
                );
            }
        }
    }
}
