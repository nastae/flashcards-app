package com.flashcards.flashcards_service.dto.quiz;

import com.flashcards.flashcards_service.enums.quiz.StudyDirection;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StartQuizRequestDto(
        @NotNull StudyDirection studyDirection,
        @Positive Integer questionLimit
) {
}
