package com.flashcards.flashcards_service.web;

import com.flashcards.flashcards_service.exception.YouTubeMetadataException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(YouTubeMetadataException.class)
    public ResponseEntity<ApiErrorResponse> handleYouTubeMetadataException(
            YouTubeMetadataException exception
    ) {
        return ResponseEntity
                .unprocessableContent()
                .body(new ApiErrorResponse(exception.getMessage()));
    }
}
