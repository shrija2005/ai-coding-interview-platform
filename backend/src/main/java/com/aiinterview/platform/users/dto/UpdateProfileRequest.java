package com.aiinterview.platform.users.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateProfileRequest(
        @Size(max = 100) String displayName,
        @Size(max = 2000) String bio,
        String githubUrl,
        String linkedinUrl,
        List<String> skills
) {}
