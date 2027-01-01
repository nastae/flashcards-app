package com.flashcards.flashcards_service.repository.learningmaterial;

import com.flashcards.flashcards_service.entity.learningmaterial.LearningMaterialFlashcardImport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface LearningMaterialFlashcardImportRepository extends JpaRepository<LearningMaterialFlashcardImport, Long> {

    @Query("""
            SELECT i.learningMaterialFlashcard.id
            FROM LearningMaterialFlashcardImport i
            WHERE i.group.id = :groupId
                AND i.learningMaterialFlashcard.learningMaterial.id = :learningMaterialId
            """)
    Set<Long> findImportedFlashcardIds(
            @Param("learningMaterialId") Long learningMaterialId,
            @Param("groupId") Long groupId
    );

    boolean existsByGroupIdAndLearningMaterialFlashcardId(
            Long groupId,
            Long learningMaterialFlashcardId
    );
}
