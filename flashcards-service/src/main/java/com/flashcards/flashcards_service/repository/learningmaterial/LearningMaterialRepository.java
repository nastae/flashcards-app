package com.flashcards.flashcards_service.repository.learningmaterial;

import com.flashcards.flashcards_service.entity.learningmaterial.LearningMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningMaterialRepository extends JpaRepository<LearningMaterial, Long> {
}
