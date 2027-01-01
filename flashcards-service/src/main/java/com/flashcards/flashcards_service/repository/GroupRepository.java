package com.flashcards.flashcards_service.repository;

import com.flashcards.flashcards_service.entity.Group;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, Long> {

    List<Group> findByDeletedFalse();

    Page<Group> findAllByNameContainingIgnoreCaseAndDeletedFalse(String name, Pageable pageable);

    Optional<Group> findByIdAndDeletedFalse(Long id);

    Page<Group> findAllByIsPublicTrueAndDeletedFalseAndNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    List<Group> findAllByDeletedFalseAndLearningLanguageCodeAndNativeLanguageCodeOrderByNameAsc(
        String learningLanguageCode,
        String nativeLanguageCode
    );
}
