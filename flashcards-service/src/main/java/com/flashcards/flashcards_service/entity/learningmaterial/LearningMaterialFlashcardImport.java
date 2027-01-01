package com.flashcards.flashcards_service.entity.learningmaterial;

import com.flashcards.flashcards_service.entity.Flashcard;
import com.flashcards.flashcards_service.entity.Group;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "learning_material_flashcard_imports",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_lm_flashcard_import_group",
                        columnNames = {"group_id", "learning_material_flashcard_id"}
                ),
                @UniqueConstraint(
                        name = "uk_lm_flashcard_import_flashcard",
                        columnNames = "flashcard_id"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningMaterialFlashcardImport {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "learning_material_flashcard_id", nullable = false)
        private LearningMaterialFlashcard learningMaterialFlashcard;

        @OneToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "flashcard_id", nullable = false)
        private Flashcard flashcard;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "group_id", nullable = false)
        private Group group;

        @Column(name = "imported_at", nullable = false, updatable = false)
        private OffsetDateTime importedAt;
}
