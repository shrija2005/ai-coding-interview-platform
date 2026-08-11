package com.aiinterview.platform.ai;

import com.aiinterview.platform.ai.dto.AiTextResponse;
import com.aiinterview.platform.ai.dto.ExplainCodeRequest;
import com.aiinterview.platform.ai.dto.ReviewCodeRequest;
import com.aiinterview.platform.auth.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai/coach")
@Tag(name = "AI Coach", description = "Code explanation, review, complexity analysis, and edge case generation")
public class AiCoachController {

    private final AiCoachService aiCoachService;

    public AiCoachController(AiCoachService aiCoachService) {
        this.aiCoachService = aiCoachService;
    }

    @PostMapping("/explain")
    @Operation(summary = "Explain what a piece of code does")
    public ResponseEntity<AiTextResponse> explain(@AuthenticationPrincipal User user,
                                                    @Valid @RequestBody ExplainCodeRequest request) {
        return ResponseEntity.ok(aiCoachService.explainCode(user.getId(), request));
    }

    @PostMapping("/review")
    @Operation(summary = "Review code for correctness, edge cases, and optimizations")
    public ResponseEntity<AiTextResponse> review(@AuthenticationPrincipal User user,
                                                   @Valid @RequestBody ReviewCodeRequest request) {
        return ResponseEntity.ok(aiCoachService.reviewCode(user.getId(), request));
    }

    @PostMapping("/complexity")
    @Operation(summary = "Explain the time and space complexity of a solution")
    public ResponseEntity<AiTextResponse> complexity(@AuthenticationPrincipal User user,
                                                       @Valid @RequestBody ExplainCodeRequest request) {
        return ResponseEntity.ok(aiCoachService.explainComplexity(user.getId(), request));
    }

    @PostMapping("/edge-cases")
    @Operation(summary = "Generate edge cases relevant to this problem and solution")
    public ResponseEntity<AiTextResponse> edgeCases(@AuthenticationPrincipal User user,
                                                      @Valid @RequestBody ReviewCodeRequest request) {
        return ResponseEntity.ok(aiCoachService.generateEdgeCases(user.getId(), request));
    }
}
