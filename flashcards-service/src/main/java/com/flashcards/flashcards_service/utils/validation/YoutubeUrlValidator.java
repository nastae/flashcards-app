package com.flashcards.flashcards_service.utils.validation;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;

@Slf4j
@UtilityClass
public class YoutubeUrlValidator {

    public void validateYoutubeUrl(String youtubeUrl) {
        try {
            URI uri = URI.create(youtubeUrl);
            String host = uri.getHost();

            if (!"https".equalsIgnoreCase(uri.getScheme()) ||
                    host == null ||
                    !(
                            host.equalsIgnoreCase("youtube.com") ||
                                    host.endsWith(".youtube.com") ||
                                    host.equalsIgnoreCase("youtu.be")
                    )) {
                log.error("Invalid YouTube URL. host: {}",
                        host
                );

                throw new IllegalArgumentException(
                        "Invalid YouTube URL"
                );
            }
        } catch (IllegalArgumentException e) {
            log.error("Please provide a valid YouTube URL", e);

            throw new IllegalArgumentException(
                    "Please provide a valid YouTube URL"
            );
        }
    }

}
