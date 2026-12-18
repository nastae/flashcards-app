package com.flashcards.flashcards_service.mapper;

import com.flashcards.flashcards_service.dto.GroupResponseDto;
import com.flashcards.flashcards_service.dto.quiz.ActiveQuizResponseDto;
import com.flashcards.flashcards_service.entity.Group;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(componentModel = "spring")
public interface GroupMapper {

    @Mapping(target = "isPublic", expression = "java(group.isPublic())")
    GroupResponseDto toResponseDto(Group group);

    @Mapping(target = "isPublic", expression = "java(group.isPublic())")
    GroupResponseDto toResponseDto(
            Group group,
            Long activeFlashcardCount,
            ActiveQuizResponseDto activeQuiz,
            Long nativeToLearningQuestionCount,
            Long nativeToLearningAnswerCount,
            Long learningToNativeQuestionCount,
            Long learningToNativeAnswerCount
    );
}
