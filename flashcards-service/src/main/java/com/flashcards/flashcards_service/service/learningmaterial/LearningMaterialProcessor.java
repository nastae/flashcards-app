package com.flashcards.flashcards_service.service.learningmaterial;

import com.flashcards.flashcards_service.event.learningmaterial.LearningMaterialRequestEvent;
import com.flashcards.flashcards_service.service.LanguageService;
import com.flashcards.flashcards_service.service.learningmaterial.ai.model.GeneratedLearningContent;
import com.flashcards.flashcards_service.service.learningmaterial.ai.port.LearningContentGenerator;
import com.flashcards.flashcards_service.service.learningmaterial.model.LearningMaterialGenerationData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class LearningMaterialProcessor {

    private final LearningMaterialProcessingService learningMaterialProcessingService;
    private final LearningContentGenerator learningContentGenerator;
    private final LanguageService languageService;
    private final GeneratedLearningContentValidator generatedLearningContentValidator;

    @Async("learningMaterialExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void process(LearningMaterialRequestEvent event) {
        Long id = event.learningMaterialId();

        try {
            LearningMaterialGenerationData generationData = learningMaterialProcessingService
                    .markAsProcessing(id);

            String learningLanguage = languageService.getEnglishName(
                    generationData.learningLanguageCode()
            );

            String nativeLanguage = languageService.getEnglishName(
                    generationData.nativeLanguageCode()
            );

            log.info("Starting learning material generation: {}", id);

            GeneratedLearningContent generatedContent = learningContentGenerator
                    .generate(
                            generationData.youtubeUrl(),
                            learningLanguage,
                            nativeLanguage
                    );

            generatedLearningContentValidator.validate(generatedContent);

            learningMaterialProcessingService.complete(id, generatedContent);

            log.info("Learning material generation completed. Id: {}", id);

        } catch(Exception e) {
            log.error("Failed to generate learning material. Id: {}", id, e);

            try {
                learningMaterialProcessingService.markAsFailed(
                        id,
                        "Learning material generation failed"
                );
            } catch (Exception statusException) {
                log.error(
                        "Could not update failed status for learning material: {}",
                        id,
                        statusException
                );
            }
        }
    }
}
