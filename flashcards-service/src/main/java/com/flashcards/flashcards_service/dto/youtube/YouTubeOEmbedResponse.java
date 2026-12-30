package com.flashcards.flashcards_service.dto.youtube;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record YouTubeOEmbedResponse(
        String title,
        String author_name,

        @JsonProperty("thumbnail_url")
        String thumbnailUrl,

        String provider_name
) {
}
