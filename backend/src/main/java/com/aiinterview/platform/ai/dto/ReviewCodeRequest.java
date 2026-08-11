package com.aiinterview.platform.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record ReviewCodeRequest(@NotBlank String language, @NotBlank String sourceCode, String problemDescription) {}
