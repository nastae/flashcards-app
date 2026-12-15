package com.flashcards.flashcards_service.entity.learningmaterial;

import com.flashcards.flashcards_service.entity.Flashcard;
import com.flashcards.flashcards_service.enums.learningmaterial.LearningMaterialFlashcardStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "learning_material_flashcards")
@Getter
@Setter
public class LearningMaterialFlashcard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "learning_material_id", nullable = false)
    private LearningMaterial learningMaterial;

    @Column(name = "learning_word", nullable = false)
    private String learningWord;

    @Column(name = "native_word", nullable = false)
    private String nativeWord;

    @Column(name = "definition", nullable = false)
    private String definition;

//    TODO: maybe dont need it, check workflow
    @Column(name = "image_url")
    private String imageUrl;

    @Enumerated(STRING)
    @Column(nullable = false, length = 20)
    private LearningMaterialFlashcardStatus status;

    @OneToOne(fetch = LAZY)
    @JoinColumn(name = "imported_flashcard_id", unique = true)
    private Flashcard importedFlashcard;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
