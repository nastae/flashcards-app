package com.flashcards.flashcards_service.service.learningmaterial.ai.adapter.gemini;

import com.google.genai.types.Schema;
import com.google.genai.types.Type;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Map;

@UtilityClass
public class GeminiResponseSchema {

    public Schema create() {
        Schema flashcardSchema = Schema.builder()
                .type(Type.Known.OBJECT)
                .properties(Map.of(
                        "learningWord", Schema.builder()
                                .type(Type.Known.STRING)
                                .build(),
                        "nativeWord", Schema.builder()
                                .type(Type.Known.STRING)
                                .build(),
                        "definition", Schema.builder()
                                .type(Type.Known.STRING)
                                .build()
                ))
                .required(List.of(
                        "learningWord",
                        "nativeWord",
                        "definition"
                ))
                .build();

        return Schema.builder()
                .type(Type.Known.OBJECT)
                .properties(Map.of(
                        "summary", Schema.builder()
                                .type(Type.Known.STRING)
                                .build(),
                        "flashcards", Schema.builder()
                                .type(Type.Known.ARRAY)
                                .items(flashcardSchema)
                                .build()
                ))
                .required(List.of(
                        "summary",
                        "flashcards"
                ))
                .build();
    }
}
