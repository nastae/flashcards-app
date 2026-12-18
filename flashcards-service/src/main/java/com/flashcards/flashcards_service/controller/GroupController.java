package com.flashcards.flashcards_service.controller;

import com.flashcards.flashcards_service.dto.GroupRequestDto;
import com.flashcards.flashcards_service.dto.GroupResponseDto;
import com.flashcards.flashcards_service.dto.common.PageResponseDto;
import com.flashcards.flashcards_service.enums.group.GroupSortOption;
import com.flashcards.flashcards_service.service.GroupService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    public ResponseEntity<GroupResponseDto> create(@Valid @RequestBody GroupRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(groupService.create(request));
    }

    @GetMapping("/{id}")
    public GroupResponseDto getById(@PathVariable Long id) {
        return groupService.getById(id);
    }

    @GetMapping
    public PageResponseDto<GroupResponseDto> getAll(
            @RequestParam(defaultValue = "") String search,
            @PageableDefault(size = 9, sort = "id", direction = Sort.Direction.DESC)
                    Pageable pageable,
            @RequestParam(defaultValue = "LAST_STUDIED") GroupSortOption sortBy
            ) {
        return groupService.getAll(search, pageable, sortBy);
    }

//    TODO: idea
//      List<GroupResponseDto> getAllWithFlashcardCount()
//      shows number of cards per group (better UX)

    @PutMapping("/{id}")
    public ResponseEntity<GroupResponseDto> update(@PathVariable Long id, @Valid @RequestBody GroupRequestDto request) {
        return ResponseEntity.ok(groupService.update(id, request));
    }

    @PatchMapping("/{groupId}/last-studied")
    public ResponseEntity<?> updateLastStudiedAt(
            @PathVariable Long groupId
    ) {
        groupService.updateLastStudiedAt(groupId);
        return ResponseEntity.noContent().build();
    }

//    TODO: return something, if successfully deleted or not successfully deleted
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        groupService.softDelete(id);
    }
}
