package com.aiinterview.platform.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Cors cors, Jwt jwt, Judge0 judge0, RateLimit rateLimit, Ai ai) {

    public record Cors(String allowedOrigins) {}

    public record Jwt(String secret, long accessTokenTtlMinutes, long refreshTokenTtlDays) {}

    public record Judge0(String baseUrl, String apiKey, long pollIntervalMs, int pollMaxAttempts) {}

    public record RateLimit(int submissionsPerMinute) {}

    public record Ai(String geminiApiKey, String geminiModel, String geminiBaseUrl, int requestsPerMinute) {}
}
