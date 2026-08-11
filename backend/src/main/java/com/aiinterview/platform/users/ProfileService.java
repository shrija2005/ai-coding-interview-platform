package com.aiinterview.platform.users;

import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.users.dto.ProfileResponse;
import com.aiinterview.platform.users.dto.UpdateProfileRequest;
import com.aiinterview.platform.users.entity.Profile;
import com.aiinterview.platform.users.repository.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> ApiException.notFound("PROFILE_NOT_FOUND", "Profile not found"));
        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> ApiException.notFound("PROFILE_NOT_FOUND", "Profile not found"));

        if (StringUtils.hasText(request.displayName())) {
            profile.setDisplayName(request.displayName());
        }
        if (request.bio() != null) {
            profile.setBio(request.bio());
        }
        if (request.githubUrl() != null) {
            profile.setGithubUrl(request.githubUrl());
        }
        if (request.linkedinUrl() != null) {
            profile.setLinkedinUrl(request.linkedinUrl());
        }
        if (request.skills() != null) {
            profile.setSkills(request.skills());
        }

        return toResponse(profile);
    }

    private ProfileResponse toResponse(Profile profile) {
        return new ProfileResponse(
                profile.getUserId(),
                profile.getUser().getEmail(),
                profile.getDisplayName(),
                profile.getBio(),
                profile.getAvatarUrl(),
                profile.getGithubUrl(),
                profile.getLinkedinUrl(),
                profile.getResumeUrl(),
                profile.getSkills() == null ? List.of() : List.copyOf(profile.getSkills())
        );
    }
}
