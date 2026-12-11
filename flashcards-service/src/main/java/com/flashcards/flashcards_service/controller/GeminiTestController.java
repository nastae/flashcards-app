package com.flashcards.flashcards_service.controller;

import com.flashcards.flashcards_service.dto.learningmaterial.GenerateLearningContentRequestDto;
import com.flashcards.flashcards_service.service.learningmaterial.LearningMaterialService;
import com.flashcards.flashcards_service.service.learningmaterial.ai.model.GeneratedLearningContent;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test/gemini")
@RequiredArgsConstructor
public class GeminiTestController {

    private final LearningMaterialService learningMaterialService;

    @PostMapping("/generate")
    public GeneratedLearningContent generate(
            @RequestBody GenerateLearningContentRequestDto request
            ) {
        return learningMaterialService.generateLearningContent(
                request.youtubeUrl(),
                request.learningLanguage(),
                request.nativeLanguage()
        );
    }
}
