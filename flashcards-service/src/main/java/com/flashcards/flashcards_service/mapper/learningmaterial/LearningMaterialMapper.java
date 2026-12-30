package com.flashcards.flashcards_service.mapper.learningmaterial;

import com.flashcards.flashcards_service.dto.learningmaterial.LearningMaterialResponse;
import com.flashcards.flashcards_service.dto.learningmaterial.LearningMaterialSummaryProjection;
import com.flashcards.flashcards_service.entity.learningmaterial.LearningMaterial;
import com.flashcards.flashcards_service.service.learningmaterial.model.LearningMaterialGenerationData;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LearningMaterialMapper {

    LearningMaterialResponse toResponse(LearningMaterial entity);

    @Mapping(target = "learningMaterialId", source = "entity.id")
    LearningMaterialGenerationData toGenerationData(LearningMaterial entity);

    LearningMaterialResponse fromSummaryProjectionToResponse(LearningMaterialSummaryProjection summaryProjection);
}
