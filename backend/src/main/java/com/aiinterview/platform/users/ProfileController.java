package com.aiinterview.platform.users;

import com.aiinterview.platform.auth.entity.User;
import com.aiinterview.platform.users.dto.ProfileResponse;
import com.aiinterview.platform.users.dto.UpdateProfileRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me/profile")
@Tag(name = "Profile", description = "Authenticated user's profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    @Operation(summary = "Get the current user's profile")
    public ResponseEntity<ProfileResponse> getMyProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(profileService.getProfile(user.getId()));
    }

    @PatchMapping
    @Operation(summary = "Update the current user's profile")
    public ResponseEntity<ProfileResponse> updateMyProfile(@AuthenticationPrincipal User user,
                                                             @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(profileService.updateProfile(user.getId(), request));
    }
}
