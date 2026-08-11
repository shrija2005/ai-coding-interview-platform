package com.aiinterview.platform.users.dto;

import java.util.List;
import java.util.UUID;

public record ProfileResponse(
        UUID userId,
        String email,
        String displayName,
        String bio,
        String avatarUrl,
        String githubUrl,
        String linkedinUrl,
        String resumeUrl,
        List<String> skills
) {}
