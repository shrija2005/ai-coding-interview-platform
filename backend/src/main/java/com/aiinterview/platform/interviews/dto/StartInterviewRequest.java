package com.aiinterview.platform.interviews.dto;

import com.aiinterview.platform.interviews.entity.InterviewMode;
import jakarta.validation.constraints.NotNull;

public record StartInterviewRequest(@NotNull InterviewMode mode) {}
