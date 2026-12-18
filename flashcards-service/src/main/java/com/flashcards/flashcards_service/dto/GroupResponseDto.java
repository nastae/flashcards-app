package com.flashcards.flashcards_service.dto;

import com.flashcards.flashcards_service.dto.quiz.ActiveQuizResponseDto;

import java.time.Instant;

public record GroupResponseDto(
        Long id,
        String name,
        String nativeLanguageCode,
        String learningLanguageCode,
        Long activeFlashcardCount,
        ActiveQuizResponseDto activeQuiz,

        Long nativeToLearningQuestionCount,
        Long nativeToLearningAnswerCount,

        Long learningToNativeQuestionCount,
        Long learningToNativeAnswerCount,

        Instant lastStudiedAt,

        boolean isPublic
) {
}
