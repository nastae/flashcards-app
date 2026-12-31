package com.flashcards.flashcards_service.repository.learningmaterial;

import com.flashcards.flashcards_service.dto.learningmaterial.LearningMaterialSummaryProjection;
import com.flashcards.flashcards_service.entity.learningmaterial.LearningMaterial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LearningMaterialRepository extends JpaRepository<LearningMaterial, Long> {

    @Deprecated
    Page<LearningMaterial> findAllByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query(value = """
            SELECT
                lm.id AS id,
                lm.status AS status,
                lm.failureReason AS failureReason,
                lm.summary AS summary,
                lm.title AS title,
                lm.youtubeUrl AS youtubeUrl,
                lm.thumbnailUrl AS thumbnailUrl,
                lm.nativeLanguageCode AS nativeLanguageCode,
                lm.learningLanguageCode AS learningLanguageCode,
                lm.updatedAt AS updatedAt,
                COUNT(lf.id) AS flashcardCount
            FROM LearningMaterial lm
            LEFT JOIN LearningMaterialFlashcard lf ON lf.learningMaterial = lm
            WHERE (:search IS NULL OR :search = ''
                OR LOWER(lm.title) LIKE LOWER(CONCAT('%', :search, '%'))
            ) AND lm.deleted = false
            GROUP BY
                lm.id,
                lm.status,
                lm.failureReason,
                lm.summary,
                lm.title,
                lm.youtubeUrl,
                lm.thumbnailUrl,
                lm.nativeLanguageCode,
                lm.learningLanguageCode,
                lm.updatedAt
            """,
        countQuery = """
                SELECT COUNT(lm.id)
                FROM LearningMaterial lm
                WHERE (:search IS NULL OR :search = ''
                    OR LOWER(lm.title) LIKE LOWER(CONCAT('%', :search, '%'))
                ) AND lm.deleted = false
                """
    )
    Page<LearningMaterialSummaryProjection> findAllWithFlashcardCount(
            @Param("search") String search,
            Pageable pageable
    );

    Optional<LearningMaterial> findByIdAndDeletedFalse(Long id);
}
