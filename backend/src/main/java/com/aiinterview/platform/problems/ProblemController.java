package com.aiinterview.platform.problems;

import com.aiinterview.platform.common.dto.PageResponse;
import com.aiinterview.platform.problems.dto.CreateProblemRequest;
import com.aiinterview.platform.problems.dto.ProblemDetailResponse;
import com.aiinterview.platform.problems.dto.ProblemSummaryResponse;
import com.aiinterview.platform.problems.entity.Difficulty;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/problems")
@Tag(name = "Problems", description = "Problem catalog")
public class ProblemController {

    private final ProblemService problemService;

    public ProblemController(ProblemService problemService) {
        this.problemService = problemService;
    }

    @GetMapping
    @Operation(summary = "Search problems by difficulty, tag, and company")
    public ResponseEntity<PageResponse<ProblemSummaryResponse>> search(
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String company,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(problemService.search(difficulty, tag, company, pageable)));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get a problem's full detail by slug")
    public ResponseEntity<ProblemDetailResponse> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(problemService.getBySlug(slug));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a problem (admin only)")
    public ResponseEntity<ProblemDetailResponse> create(@Valid @RequestBody CreateProblemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(problemService.create(request));
    }
}
