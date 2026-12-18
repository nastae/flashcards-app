package com.flashcards.flashcards_service.utils.group;

import com.flashcards.flashcards_service.enums.group.GroupSortOption;
import lombok.experimental.UtilityClass;
import org.springframework.data.domain.Sort;

@UtilityClass
public class GroupSort {

    public Sort toSort(GroupSortOption sortOption) {
        return switch (sortOption) {
            case LAST_STUDIED -> Sort.by(
                    Sort.Order.desc("lastStudiedAt").nullsLast(),
                    Sort.Order.desc("id")
            );
            case NAME -> Sort.by(
                    Sort.Order.asc("name"),
                    Sort.Order.desc("id")
            );
            case VISIBILITY -> Sort.by(
                    Sort.Order.desc("isPublic"),
                    Sort.Order.asc("name"),
                    Sort.Order.desc("id")
            );
            case LANGUAGE_PAIR -> Sort.by(
                    Sort.Order.asc("learningLanguageCode"),
                    Sort.Order.asc("nativeLanguageCode"),
                    Sort.Order.desc("id")
            );
        };
    }
}
