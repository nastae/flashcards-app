package com.flashcards.flashcards_service.exception;

public class YouTubeMetadataException extends RuntimeException {

    public YouTubeMetadataException(String message) {
        super(message);
    }

    public YouTubeMetadataException(String message, Throwable cause) {
        super(message, cause);
    }
}
