package com.aiinterview.platform.ai.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeminiResponse(List<GeminiResponseCandidate> candidates) {

    public String firstText() {
        if (candidates == null || candidates.isEmpty()) return "";
        GeminiResponseContent content = candidates.get(0).content();
        if (content == null || content.parts() == null || content.parts().isEmpty()) return "";
        return content.parts().get(0).text();
    }
}
