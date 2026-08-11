package com.aiinterview.platform.problems.dto;

import com.aiinterview.platform.problems.entity.Difficulty;

import java.util.List;
import java.util.UUID;

public record ProblemSummaryResponse(
        UUID id,
        String slug,
        String title,
        Difficulty difficulty,
        List<String> tags,
        List<String> companies
) {}
