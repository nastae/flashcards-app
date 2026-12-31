package com.flashcards.flashcards_service.service.learningmaterial;

import com.flashcards.flashcards_service.dto.common.PageResponseDto;
import com.flashcards.flashcards_service.dto.learningmaterial.CreateLearningMaterialRequest;
import com.flashcards.flashcards_service.dto.learningmaterial.LearningMaterialResponse;
import com.flashcards.flashcards_service.dto.learningmaterial.LearningMaterialSummaryProjection;
import com.flashcards.flashcards_service.dto.youtube.YoutubeMetadata;
import com.flashcards.flashcards_service.entity.learningmaterial.LearningMaterial;
import com.flashcards.flashcards_service.event.learningmaterial.LearningMaterialRequestEvent;
import com.flashcards.flashcards_service.mapper.learningmaterial.LearningMaterialMapper;
import com.flashcards.flashcards_service.repository.LanguageRepository;
import com.flashcards.flashcards_service.repository.learningmaterial.LearningMaterialRepository;
import com.flashcards.flashcards_service.service.youtube.YouTubeMetadataService;
import com.flashcards.flashcards_service.utils.validation.YoutubeUrlValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialStatus.PENDING;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
@Slf4j
public class LearningMaterialService {

    private final LearningMaterialRepository learningMaterialRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final LanguageRepository languageRepository;
    private final LearningMaterialMapper learningMaterialMapper;
    private final YouTubeMetadataService youtubeMetadataService;

    @Transactional
    public LearningMaterialResponse create(
            CreateLearningMaterialRequest request
    ) {
        validateLanguages(request);
        YoutubeUrlValidator.validateYoutubeUrl(request.youtubeUrl());

        YoutubeMetadata youtubeMetadata = youtubeMetadataService.getVideoMetadata(request.youtubeUrl());

        LearningMaterial learningMaterial = new LearningMaterial();
        learningMaterial.setYoutubeUrl(request.youtubeUrl());
        learningMaterial.setTitle(youtubeMetadata.title());
        learningMaterial.setThumbnailUrl(youtubeMetadata.thumbnailUrl());
        learningMaterial.setNativeLanguageCode(request.nativeLanguageCode());
        learningMaterial.setLearningLanguageCode(request.learningLanguageCode());
        learningMaterial.setStatus(PENDING);

        LearningMaterial saved = learningMaterialRepository.save(learningMaterial);

        eventPublisher.publishEvent(
                new LearningMaterialRequestEvent(saved.getId())
        );

        return learningMaterialMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public LearningMaterialResponse getById(Long id) {
        LearningMaterial learningMaterial = learningMaterialRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> {
                    log.warn(
                            "Learning material not found. Id: {}",
                            id
                    );

                    return new ResponseStatusException(
                            NOT_FOUND,
                            "LEarning material not found"
                    );
                });

        return learningMaterialMapper.toResponse(learningMaterial);
    }

    public PageResponseDto<LearningMaterialResponse> getAll(String search, Pageable pageable) {
        Page<LearningMaterialSummaryProjection> page = learningMaterialRepository
                .findAllWithFlashcardCount(search, pageable);

        return PageResponseDto.from(page.map(learningMaterialMapper::fromSummaryProjectionToResponse));
    }

    @Transactional
    public void delete(Long id) {
        LearningMaterial learningMaterial = learningMaterialRepository
                .findByIdAndDeletedFalse(id)
                .orElseThrow(() -> {
                    log.warn("Learning material not found. Id: {}", id);

                    return new ResponseStatusException(
                            NOT_FOUND,
                            "Learning material not found"
                    );
                });

        learningMaterial.setDeleted(true);
    }

    void validateLanguages(CreateLearningMaterialRequest request) {
        if (request.nativeLanguageCode().equals(request.learningLanguageCode())) {
            log.error(
                    "Native and learning languages must be different. Both are: {}",
                    request.nativeLanguageCode()
            );

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Native and learning languages must be different"
            );
        }

        if (!languageRepository.existsByCodeAndEnabledTrue(request.nativeLanguageCode())) {
            log.error(
                    "Unsupported native language: {}",
                    request.nativeLanguageCode()
            );

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Unsupported native language."
            );
        }

        if (!languageRepository.existsByCodeAndEnabledTrue(request.learningLanguageCode())) {
            log.error(
                    "Unsupported learning language: {}",
                    request.learningLanguageCode()
            );

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Unsupported learning language."
            );
        }
    }
}
