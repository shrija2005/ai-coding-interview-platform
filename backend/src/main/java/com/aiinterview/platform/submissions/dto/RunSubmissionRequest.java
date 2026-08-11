package com.aiinterview.platform.submissions.dto;

import jakarta.validation.constraints.NotBlank;

public record RunSubmissionRequest(
        @NotBlank String language,
        @NotBlank String sourceCode
) {}
