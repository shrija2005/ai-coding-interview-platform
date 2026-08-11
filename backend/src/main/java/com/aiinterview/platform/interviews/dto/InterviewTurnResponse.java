package com.aiinterview.platform.interviews.dto;

import com.aiinterview.platform.interviews.entity.TurnRole;

import java.time.Instant;

public record InterviewTurnResponse(TurnRole role, String content, Instant createdAt) {}
