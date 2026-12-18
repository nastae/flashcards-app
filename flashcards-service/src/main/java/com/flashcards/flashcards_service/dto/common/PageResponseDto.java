package com.flashcards.flashcards_service.dto.common;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponseDto<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int size,
        int number,
        boolean first,
        boolean last
) {
    public static <T> PageResponseDto<T> from(Page<T> page) {
        return from(page.getContent(), page);
    }

    public static <T> PageResponseDto<T> from(List<T> content, Page<?> page) {
        return new PageResponseDto<T>(
                content,
                page.getTotalElements(),
                page.getTotalPages(),
                page.getSize(),
                page.getNumber(),
                page.isFirst(),
                page.isLast()
        );
    }
}
