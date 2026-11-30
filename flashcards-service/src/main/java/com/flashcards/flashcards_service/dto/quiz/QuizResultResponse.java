package com.flashcards.flashcards_service.dto.quiz;

import com.flashcards.flashcards_service.enums.quiz.StudyDirection;

public record QuizResultResponse(
        Long sessionId,
        int correctAnswers,
        int totalQuestions,
        double percentage,
        StudyDirection studyDirection,
        Integer questionLimit
) {
}
