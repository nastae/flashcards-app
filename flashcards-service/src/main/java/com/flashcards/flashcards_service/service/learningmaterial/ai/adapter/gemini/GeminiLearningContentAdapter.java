package com.flashcards.flashcards_service.service.learningmaterial.ai.adapter.gemini;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashcards.flashcards_service.service.learningmaterial.ai.model.GeneratedLearningContent;
import com.flashcards.flashcards_service.service.learningmaterial.ai.port.LearningContentGenerator;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;

@Component
@Slf4j
public class GeminiLearningContentAdapter implements LearningContentGenerator {

    private final Client geminiClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public GeminiLearningContentAdapter(
            Client geminiClient,
            ObjectMapper objectMapper,
            @Value("${gemini.model}") String model
    ) {
        this.geminiClient = geminiClient;
        this.objectMapper = objectMapper;
        this.model = model;
    }

    @Override
    public GeneratedLearningContent generate(
            String youtubeUrl,
            String learningLanguage,
            String nativeLanguage
    ) {
        validateYoutubeUrl(youtubeUrl);

        String prompt = buildPrompt(youtubeUrl, learningLanguage, nativeLanguage);
        Content content = Content.fromParts(
                Part.fromText(prompt),
                Part.fromUri(youtubeUrl, "video/**")
        );

        GenerateContentConfig config = GenerateContentConfig.builder()
                .responseMimeType("application/json")
                .responseSchema(GeminiResponseSchema.create())
                .candidateCount(1)
                .build();

        GenerateContentResponse response = geminiClient.models.generateContent(
                model,
                content,
                config
        );

        String responseText = response.text();

        if (responseText == null || responseText.isBlank()) {
            throw new IllegalStateException(
                    "Gemini returned an empty response"
            );
        }

        try {
            GeneratedLearningContent result = objectMapper.readValue(
                    responseText,
                    GeneratedLearningContent.class
            );

            return result;
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Gemini response", e);

            throw new IllegalStateException(
                    "Failed to parse Gemini response"
            );
        }
    }

    private void validateYoutubeUrl(String youtubeUrl) {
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

    private String buildPrompt(String youtubeUrl, String learningLanguage, String nativeLanguage) {
        return
                //                - example sentence (exampleSentence keyword)
//                - difficulty level (A1-C2) (difficultyLevel keyword)
//                - image generation prompt (imageGenerationPrompt keyword)
                """
                You are an %s language teacher.
                
                Analyze this YouTube transcript.
                
                1. Write summary of the video.
                (for summary keyword summary)
                2. Select 10 useful English vocabulary words that actually appear in the transcript.
                3. For each word provide: (for list of word keyword flashcards)
                - word (learningWord keyword)
                - native word, for this case in %s language (nativeWord keyword)
                - definition based on video context (definition keyword)
                
                Return valid JSON only.
                Write summary in %s language.
                Write word, definition, example sentence, difficulty level and image generation prompt in %s.
                
                Transcript:
                YouTube video:
                %s
                """.formatted(
                learningLanguage,
                nativeLanguage,
                nativeLanguage,
                learningLanguage,
                youtubeUrl
        );
    }
}
