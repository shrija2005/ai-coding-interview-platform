package com.aiinterview.platform.problems.dto;

import com.aiinterview.platform.problems.entity.Difficulty;

import java.util.List;
import java.util.UUID;

public record ProblemDetailResponse(
        UUID id,
        String slug,
        String title,
        Difficulty difficulty,
        String description,
        String constraints,
        List<String> tags,
        List<String> companies,
        int timeLimitMs,
        int memoryLimitKb,
        List<SampleTestCase> sampleTestCases
) {
    public record SampleTestCase(String input, String expectedOutput) {}
}
