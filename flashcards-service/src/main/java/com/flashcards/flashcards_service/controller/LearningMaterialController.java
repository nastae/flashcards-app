package com.flashcards.flashcards_service.controller;

import com.flashcards.flashcards_service.dto.common.PageResponseDto;
import com.flashcards.flashcards_service.dto.learningmaterial.CreateLearningMaterialRequest;
import com.flashcards.flashcards_service.dto.learningmaterial.LearningMaterialResponse;
import com.flashcards.flashcards_service.service.learningmaterial.LearningMaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.ACCEPTED;

@RestController
@RequestMapping("/api/learning-materials")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class LearningMaterialController {

    private final LearningMaterialService learningMaterialService;

    @PostMapping
    public ResponseEntity<LearningMaterialResponse> create(
            @Valid @RequestBody CreateLearningMaterialRequest request
            ) {
        LearningMaterialResponse response = learningMaterialService
                .create(request);

        return ResponseEntity
                .status(ACCEPTED)
                .body(response);
    }

//   TODO: Later, you can expand the GET response to include the summary and generated flashcards.
    @GetMapping("/{id}")
    public ResponseEntity<LearningMaterialResponse> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                learningMaterialService.getById(id)
        );
    }

    @GetMapping
    public PageResponseDto<LearningMaterialResponse> getAll(
            @RequestParam(defaultValue = "") String search,
            @PageableDefault(
                    size = 9,
                    sort = "id",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return learningMaterialService.getAll(search, pageable);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        learningMaterialService.delete(id);
    }
}
