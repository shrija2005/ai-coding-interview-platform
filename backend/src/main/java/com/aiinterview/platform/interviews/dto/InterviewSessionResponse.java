package com.aiinterview.platform.interviews.dto;

import com.aiinterview.platform.interviews.entity.InterviewMode;
import com.aiinterview.platform.interviews.entity.InterviewStatus;

import java.util.List;
import java.util.UUID;

public record InterviewSessionResponse(
        UUID id,
        InterviewMode mode,
        InterviewStatus status,
        List<InterviewTurnResponse> turns,
        String feedback,
        Integer communicationScore,
        Integer technicalScore
) {}
