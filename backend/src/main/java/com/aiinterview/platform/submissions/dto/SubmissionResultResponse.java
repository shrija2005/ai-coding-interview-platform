package com.aiinterview.platform.submissions.dto;

import com.aiinterview.platform.submissions.entity.SubmissionStatus;

import java.time.Instant;
import java.util.UUID;

public record SubmissionResultResponse(
        UUID id,
        String language,
        SubmissionStatus status,
        boolean isSubmit,
        Integer runtimeMs,
        Integer memoryKb,
        int passedTests,
        int totalTests,
        String stderr,
        Instant createdAt
) {}
