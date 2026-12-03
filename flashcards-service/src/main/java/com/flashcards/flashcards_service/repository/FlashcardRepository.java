package com.flashcards.flashcards_service.repository;

import com.flashcards.flashcards_service.dto.flashcard.FlashcardEligibilityCountProjection;
import com.flashcards.flashcards_service.dto.quiz.GroupQuizCountProjection;
import com.flashcards.flashcards_service.entity.Flashcard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {

    List<Flashcard> findByGroupIdAndDeletedFalse(Long groupId);

    @Query("""
            SELECT f.group.id AS groupId, COUNT(f.id) AS activeFlashcardCount
            FROM Flashcard f
            WHERE f.group.id IN :groupIds
                AND f.deleted = false
                AND f.frontText IS NOT NULL
                AND TRIM(f.frontText) <> ''
            GROUP BY f.group.id
            """)
    List<GroupQuizCountProjection> countQuizEligibleByGroupId(
            @Param("groupIds") List<Long> groupIds
    );

    @Query("""
            SELECT f
            FROM Flashcard f
            WHERE f.group.id = :groupId
                AND f.deleted = false
                AND f.frontText IS NOT NULL
                AND TRIM(f.frontText) <> ''
            """)
    List<Flashcard> findActiveQuizCardsByGroupId(@Param("groupId") Long groupId);

    @Query(value = """
            WITH native_to_learning AS (
                SELECT
                    group_id,
                    LOWER(
                        COALESCE(
                            NULLIF(TRIM(native_word), ''),
                            NULLIF(TRIM(back_text), ''),
                            NULLIF(TRIM(image_url), '')
                       )
                    ) AS question_text,
                    LOWER(TRIM(front_text)) AS answer_text
                FROM flashcards
                WHERE deleted = false
                    AND group_id IN (:groupIds)
                    AND front_text IS NOT NULL
                    AND TRIM(front_text) <> ''
                    AND (
                        NULLIF(TRIM(native_word), '') IS NOT NULL
                        OR NULLIF(TRIM(back_text), '') IS NOT NULL
                        OR NULLIF(TRIM(image_url), '') IS NOT NULL
                    )
            ),
            learning_to_native AS (
                SELECT
                    group_id,
                    LOWER(TRIM(front_text)) AS question_text,
                    LOWER(TRIM(native_word)) AS answer_text
                FROM flashcards
                WHERE deleted = false
                    AND group_id IN (:groupIds)
                    AND front_text IS NOT NULL
                    AND TRIM(front_text) <> ''
                    AND native_word IS NOT NULL
                    AND TRIM(native_word) <> ''
            ),
            native_counts AS (
                SELECT
                    group_id,
                    COUNT(DISTINCT question_text) AS question_count,
                    COUNT(DISTINCT answer_text) AS answer_count
                FROM native_to_learning
                GROUP BY group_id
            ),
            learning_counts AS (
                SELECT
                    group_id,
                    COUNT(DISTINCT question_text) AS question_count,
                    COUNT(DISTINCT answer_text) AS answer_count
                FROM learning_to_native
                GROUP BY group_id
            )
            SELECT
                g.id AS "groupId",
                COALESCE(n.question_count, 0) AS "nativeToLearningQuestionCount",
                COALESCE(n.answer_count, 0) AS "nativeToLearningAnswerCount",
                COALESCE(l.question_count, 0) AS "learningToNativeQuestionCount",
                COALESCE(l.answer_count, 0) AS "learningToNativeAnswerCount"
            FROM groups g
            LEFT JOIN native_counts n ON n.group_id = g.id
            LEFT JOIN learning_counts l ON l.group_id = g.id
            WHERE g.id IN (:groupIds)
            """, nativeQuery = true)
    List<FlashcardEligibilityCountProjection> findEligibilityCountsByGroupIds(
            @Param("groupIds") List<Long> groupIds
    );
}
