package com.flashcards.flashcards_service.service;

import com.flashcards.flashcards_service.dto.LanguageResponse;
import com.flashcards.flashcards_service.entity.Language;
import com.flashcards.flashcards_service.mapper.LanguageMapper;
import com.flashcards.flashcards_service.repository.LanguageRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LanguageService {

    private final LanguageRepository languageRepository;
    private final LanguageMapper languageMapper;

    @Transactional(readOnly = true)
    @Cacheable("languages")
    public List<LanguageResponse> getLanguages() {
        return languageRepository.findAllByEnabledTrueOrderByEnglishNameAsc()
                .stream()
                .map(languageMapper::toResponse)
                .toList();
    }

    public String getEnglishName(String code) {
        return languageRepository.findById(code)
                .map(Language::getEnglishName)
                .orElseThrow(() -> {
                    log.error("Language not found. Code: {}", code);

                    return new EntityNotFoundException(
                            "Language not found"
                    );
                });
    }
}
