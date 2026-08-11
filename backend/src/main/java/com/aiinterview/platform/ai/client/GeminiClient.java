package com.aiinterview.platform.ai.client;

import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.config.AppProperties;
import com.aiinterview.platform.config.RateLimiterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.UUID;

/**
 * Thin wrapper around Google's Gemini free-tier "generateContent" REST endpoint.
 * Kept provider-specific logic isolated here so swapping in OpenRouter later (or
 * falling back to it when Gemini's free quota is exhausted) only touches this class.
 */
@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private final RestClient restClient;
    private final AppProperties properties;
    private final RateLimiterService rateLimiterService;

    public GeminiClient(RestClient restClient, AppProperties properties, RateLimiterService rateLimiterService) {
        this.restClient = restClient;
        this.properties = properties;
        this.rateLimiterService = rateLimiterService;
    }

    /**
     * @param callerKey identifies who's making the call (typically the user id) for per-caller rate limiting.
     */
    public String generate(UUID callerKey, String systemPreamble, String userMessage) {
        return generate(callerKey, systemPreamble, userMessage, 0.4, 1024);
    }

    public String generate(UUID callerKey, String systemPreamble, String userMessage, double temperature, int maxTokens) {
        enforceRateLimit(callerKey);

        if (properties.ai() == null || properties.ai().geminiApiKey() == null || properties.ai().geminiApiKey().isBlank()) {
            throw ApiException.badRequest("AI_NOT_CONFIGURED",
                    "AI features are not configured on this server yet (missing GEMINI_API_KEY)");
        }

        GeminiRequest request = GeminiRequest.singleUserTurn(systemPreamble, userMessage, temperature, maxTokens);
        String url = "%s/models/%s:generateContent?key=%s".formatted(
                properties.ai().geminiBaseUrl(), properties.ai().geminiModel(), properties.ai().geminiApiKey());

        try {
            GeminiResponse response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(GeminiResponse.class);

            if (response == null || response.firstText().isBlank()) {
                throw ApiException.badRequest("AI_EMPTY_RESPONSE", "The AI model returned an empty response");
            }
            return response.firstText();
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Gemini request failed", e);
            throw ApiException.badRequest("AI_PROVIDER_UNAVAILABLE", "The AI service is temporarily unavailable");
        }
    }

    private void enforceRateLimit(UUID callerKey) {
        int limit = properties.ai() != null ? properties.ai().requestsPerMinute() : 5;
        String key = "ratelimit:ai:" + callerKey;
        boolean allowed = rateLimiterService.tryAcquire(key, limit, Duration.ofMinutes(1));
        if (!allowed) {
            throw ApiException.tooManyRequests("AI_RATE_LIMITED", "Too many AI requests -- please wait a moment");
        }
    }
}
