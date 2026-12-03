package com.flashcards.flashcards_service.dto.flashcard;

public interface FlashcardEligibilityCountProjection {
    Long getGroupId();

    Long getNativeToLearningQuestionCount();
    Long getNativeToLearningAnswerCount();

    Long getLearningToNativeQuestionCount();
    Long getLearningToNativeAnswerCount();
}
