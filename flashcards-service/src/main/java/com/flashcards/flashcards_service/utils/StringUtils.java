package com.flashcards.flashcards_service.utils;

import lombok.experimental.UtilityClass;

@UtilityClass
public class StringUtils {

    public boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
