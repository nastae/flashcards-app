package com.flashcards.flashcards_service.service.learningmaterial;

import com.flashcards.flashcards_service.entity.learningmaterial.LearningMaterial;
import com.flashcards.flashcards_service.entity.learningmaterial.LearningMaterialFlashcard;
import com.flashcards.flashcards_service.mapper.learningmaterial.LearningMaterialMapper;
import com.flashcards.flashcards_service.repository.learningmaterial.LearningMaterialFlashcardRepository;
import com.flashcards.flashcards_service.repository.learningmaterial.LearningMaterialRepository;
import com.flashcards.flashcards_service.service.learningmaterial.ai.model.GeneratedFlashcard;
import com.flashcards.flashcards_service.service.learningmaterial.ai.model.GeneratedLearningContent;
import com.flashcards.flashcards_service.service.learningmaterial.model.LearningMaterialGenerationData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialFlashcardStatus.PENDING_REVIEW;
import static com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialStatus.COMPLETED;
import static com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialStatus.FAILED;
import static com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialStatus.PENDING;
import static com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialStatus.PROCESSING;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
@Slf4j
public class LearningMaterialProcessingService {

    private final LearningMaterialRepository learningMaterialRepository;
    private final LearningMaterialFlashcardRepository learningMaterialFlashcardRepository;
    private final LearningMaterialMapper learningMaterialMapper;

    @Transactional
    public LearningMaterialGenerationData markAsProcessing(Long id) {
        LearningMaterial learningMaterial = findById(id);

        if (learningMaterial.getStatus() != PENDING) {
            log.error(
                    "Learning material is not pending. Id: {}",
                    id
            );

            throw new IllegalStateException(
                    "Learning material is not pending"
            );
        }

        learningMaterial.setStatus(PROCESSING);

        return learningMaterialMapper.toGenerationData(learningMaterial);
    }

    @Transactional
    public void complete(
            Long id,
            GeneratedLearningContent generatedContent
    ) {
        LearningMaterial learningMaterial = findById(id);

        if (learningMaterial.getStatus() != PROCESSING) {
            log.warn(
                    "Skipping learning material generation. Excepted status: PROCESSING, actual status: {}, id: {}",
                    learningMaterial.getStatus(),
                    id
            );

            return;
        }

        learningMaterial.setSummary(generatedContent.summary());
        learningMaterial.setFailureReason(null);

        for (GeneratedFlashcard generatedFlashcard : generatedContent.flashcards()) {
            LearningMaterialFlashcard flashcard = new LearningMaterialFlashcard();

            flashcard.setLearningMaterial(learningMaterial);
            flashcard.setLearningWord(generatedFlashcard.learningWord());
            flashcard.setNativeWord(generatedFlashcard.nativeWord());
            flashcard.setDefinition(generatedFlashcard.definition());
            flashcard.setStatus(PENDING_REVIEW);

//            TODO: su retrieve padaryti FETCH JOIN flashcards
            learningMaterialFlashcardRepository.save(flashcard);
        }

        learningMaterial.setStatus(COMPLETED);
    }

    @Transactional
    public void markAsFailed(Long id, String reason) {
        LearningMaterial learningMaterial = findById(id);

        learningMaterial.setStatus(FAILED);
        learningMaterial.setFailureReason(reason);
    }

    @Transactional(readOnly = true)
    private LearningMaterial findById(Long id) {
        return learningMaterialRepository.findById(id)
                .orElseThrow(() -> {
                    log.error(
                            "Learning material not found. Id: {}",
                            id
                    );

                    return new ResponseStatusException(
                            NOT_FOUND,
                            "Learning material not found"
                    );
                });
    }
}
