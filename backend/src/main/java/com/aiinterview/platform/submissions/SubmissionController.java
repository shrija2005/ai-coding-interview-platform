package com.aiinterview.platform.submissions;

import com.aiinterview.platform.auth.entity.User;
import com.aiinterview.platform.common.dto.PageResponse;
import com.aiinterview.platform.submissions.dto.RunSubmissionRequest;
import com.aiinterview.platform.submissions.dto.SubmissionResultResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/problems/{slug}/submissions")
@Tag(name = "Submissions", description = "Run and submit code against a problem")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/run")
    @Operation(summary = "Run code against the problem's sample test cases only")
    public ResponseEntity<SubmissionResultResponse> run(@AuthenticationPrincipal User user,
                                                          @PathVariable String slug,
                                                          @Valid @RequestBody RunSubmissionRequest request) {
        return ResponseEntity.ok(submissionService.runOrSubmit(user, slug, request, false));
    }

    @PostMapping
    @Operation(summary = "Submit code against all of the problem's test cases")
    public ResponseEntity<SubmissionResultResponse> submit(@AuthenticationPrincipal User user,
                                                             @PathVariable String slug,
                                                             @Valid @RequestBody RunSubmissionRequest request) {
        return ResponseEntity.ok(submissionService.runOrSubmit(user, slug, request, true));
    }

    @GetMapping
    @Operation(summary = "Get the current user's submission history for this problem")
    public ResponseEntity<PageResponse<SubmissionResultResponse>> history(
            @AuthenticationPrincipal User user,
            @PathVariable String slug,
            @PageableDefault(size = 20) Pageable pageable) {
        UUID problemId = submissionService.resolveProblemId(slug);
        return ResponseEntity.ok(PageResponse.from(submissionService.history(user.getId(), problemId, pageable)));
    }
}
