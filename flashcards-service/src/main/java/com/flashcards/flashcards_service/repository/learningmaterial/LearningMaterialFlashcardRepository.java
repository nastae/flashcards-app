package com.flashcards.flashcards_service.repository.learningmaterial;

import com.flashcards.flashcards_service.entity.learningmaterial.LearningMaterialFlashcard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningMaterialFlashcardRepository extends JpaRepository<LearningMaterialFlashcard, Long> {

    List<LearningMaterialFlashcard> findAllByLearningMaterialId(Long learningMaterialId);
}
