package com.aiinterview.platform.submissions.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Judge0SubmissionResult(
        String token,
        String stdout,
        String stderr,
        @JsonProperty("compile_output") String compileOutput,
        String message,
        Judge0Status status,
        @JsonProperty("time") String timeSeconds,
        @JsonProperty("memory") Integer memoryKb
) {
    public record Judge0Status(int id, String description) {}
}
