package com.aiinterview.platform.ai.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record GeminiRequest(List<Content> contents, GenerationConfig generationConfig) {

    public record Content(String role, List<Part> parts) {}

    public record Part(String text) {}

    public record GenerationConfig(Double temperature, Integer maxOutputTokens) {}

    public static GeminiRequest singleUserTurn(String systemPreamble, String userMessage, double temperature, int maxTokens) {
        String combined = systemPreamble == null ? userMessage : systemPreamble + "\n\n" + userMessage;
        return new GeminiRequest(
                List.of(new Content("user", List.of(new Part(combined)))),
                new GenerationConfig(temperature, maxTokens)
        );
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
record GeminiResponseCandidate(GeminiResponseContent content) {}

@JsonIgnoreProperties(ignoreUnknown = true)
record GeminiResponseContent(java.util.List<GeminiResponsePart> parts) {}

@JsonIgnoreProperties(ignoreUnknown = true)
record GeminiResponsePart(String text) {}
