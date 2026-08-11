package com.aiinterview.platform.problems.dto;

import com.aiinterview.platform.problems.entity.Difficulty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateProblemRequest(
        @NotBlank String slug,
        @NotBlank String title,
        @NotNull Difficulty difficulty,
        @NotBlank String description,
        String constraints,
        List<String> tags,
        List<String> companies,
        Integer timeLimitMs,
        Integer memoryLimitKb,
        @NotEmpty @Valid List<TestCaseRequest> testCases
) {
    public record TestCaseRequest(
            @NotBlank String input,
            @NotBlank String expectedOutput,
            boolean sample
    ) {}
}
