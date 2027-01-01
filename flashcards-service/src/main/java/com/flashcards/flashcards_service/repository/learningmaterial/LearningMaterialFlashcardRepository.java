package com.flashcards.flashcards_service.repository.learningmaterial;

import com.flashcards.flashcards_service.entity.learningmaterial.LearningMaterialFlashcard;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface LearningMaterialFlashcardRepository extends JpaRepository<LearningMaterialFlashcard, Long> {

    List<LearningMaterialFlashcard> findAllByLearningMaterialId(Long learningMaterialId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT f
            FROM LearningMaterialFlashcard f
            WHERE f.id IN :ids
                AND f.learningMaterial.id = :learningMaterialId
            ORDER BY f.id
            """)
    List<LearningMaterialFlashcard> findAllForImport(
            @Param("ids") Collection<Long> ids,
            @Param("learningMaterialId") Long learningMaterialId
    );

    List<LearningMaterialFlashcard> findAllByLearningMaterialIdOrderByIdAsc(Long learningMaterialId);
}
