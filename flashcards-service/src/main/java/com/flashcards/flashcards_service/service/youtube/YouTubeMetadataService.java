package com.flashcards.flashcards_service.service.youtube;

import com.flashcards.flashcards_service.dto.youtube.YouTubeOEmbedResponse;
import com.flashcards.flashcards_service.dto.youtube.YoutubeMetadata;
import com.flashcards.flashcards_service.exception.YouTubeMetadataException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
@Slf4j
public class YouTubeMetadataService {

    private static final String OEMBED_URL = "https://www.youtube.com/oembed";

    private final RestClient restClient;

    public YoutubeMetadata getVideoMetadata(String youtubeUrl) {

        var uri = UriComponentsBuilder
                .fromUriString(OEMBED_URL)
                .queryParam("url", youtubeUrl)
                .queryParam("format", "json")
                .encode()
                .build()
                .toUri();

        try {
            YouTubeOEmbedResponse response = restClient
                    .get()
                    .uri(uri)
                    .retrieve()
                    .body(YouTubeOEmbedResponse.class);

            if (response == null ||
                    response.title() == null ||
                    response.title().isBlank()) {
                log.warn(
                        "YouTube did not return a video title. Youtube URL: {}", youtubeUrl
                );

                throw new YouTubeMetadataException(
                        "YouTube did not return a video title"
                );
            }

            String title = response.title();

            if (title.length() > 100) {
                log.warn(
                        "The YouTube video title exceeds 100 characters. Youtube URL: {}", youtubeUrl
                );

                throw new YouTubeMetadataException(
                        "The YouTube video title exceeds 100 characters"
                );
            }

            return new YoutubeMetadata(title, response.thumbnailUrl());
        } catch(RestClientException exception) {
            throw new YouTubeMetadataException(
                    "Unable to retrieve YouTube video information. " +
                    "Make sure the video is publicly accessible.",
                    exception
            );
        }
    }
}
