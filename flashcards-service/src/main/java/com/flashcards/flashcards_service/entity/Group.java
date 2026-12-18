package com.flashcards.flashcards_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "groups")
//TODO: maybe to add @Getter @Setter
@Setter
@Getter
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @OneToMany(mappedBy = "group", fetch = LAZY)
    private List<Flashcard> flashcards = new ArrayList<>();

    @Column(name = "native_language_code", nullable = false, length = 35)
    private String nativeLanguageCode;

    @Column(name = "learning_language_code", nullable = false, length = 35)
    private String learningLanguageCode;

    @Column(name = "last_studied_at")
    private Instant lastStudiedAt;

    @Column(name = "is_public", nullable = false)
    private boolean isPublic;
}
