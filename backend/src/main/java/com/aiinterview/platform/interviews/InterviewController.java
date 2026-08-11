package com.aiinterview.platform.interviews;

import com.aiinterview.platform.auth.entity.User;
import com.aiinterview.platform.interviews.dto.InterviewSessionResponse;
import com.aiinterview.platform.interviews.dto.StartInterviewRequest;
import com.aiinterview.platform.interviews.dto.SubmitAnswerRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/interviews")
@Tag(name = "AI Interview", description = "Adaptive AI-driven mock interview sessions")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping
    @Operation(summary = "Start a new interview session and get the opening question")
    public ResponseEntity<InterviewSessionResponse> start(@AuthenticationPrincipal User user,
                                                            @Valid @RequestBody StartInterviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewService.start(user, request.mode()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an interview session's full transcript")
    public ResponseEntity<InterviewSessionResponse> get(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        return ResponseEntity.ok(interviewService.get(user, id));
    }

    @PostMapping("/{id}/answers")
    @Operation(summary = "Submit an answer and get the next question")
    public ResponseEntity<InterviewSessionResponse> submitAnswer(@AuthenticationPrincipal User user,
                                                                   @PathVariable UUID id,
                                                                   @Valid @RequestBody SubmitAnswerRequest request) {
        return ResponseEntity.ok(interviewService.submitAnswer(user, id, request.answer()));
    }

    @PostMapping("/{id}/end")
    @Operation(summary = "End the interview early and get AI-scored feedback")
    public ResponseEntity<InterviewSessionResponse> end(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        return ResponseEntity.ok(interviewService.end(user, id));
    }
}
