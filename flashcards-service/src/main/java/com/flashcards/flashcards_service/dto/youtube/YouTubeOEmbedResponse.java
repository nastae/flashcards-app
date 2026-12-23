package com.flashcards.flashcards_service.dto.youtube;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record YouTubeOEmbedResponse(
        String title,
        String author_name,
        String thumbnail_url,
        String provider_name
) {
}
