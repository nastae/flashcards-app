package com.flashcards.flashcards_service.dto.learningmaterial;

import com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialStatus;

import java.time.OffsetDateTime;

public interface LearningMaterialSummaryProjection {
    Long getId();
    LearningMaterialStatus getStatus();
    String getFailureReason();
    String getSummary();
    String getTitle();
    String getYoutubeUrl();
    String getThumbnailUrl();
    String getNativeLanguageCode();
    String getLearningLanguageCode();
    OffsetDateTime getUpdatedAt();
    long getFlashcardCount();
}
