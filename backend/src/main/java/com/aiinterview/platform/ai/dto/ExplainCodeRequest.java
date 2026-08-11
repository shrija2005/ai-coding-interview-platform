package com.aiinterview.platform.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record ExplainCodeRequest(@NotBlank String language, @NotBlank String sourceCode) {}
