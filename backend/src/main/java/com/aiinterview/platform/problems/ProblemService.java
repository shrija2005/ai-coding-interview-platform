package com.aiinterview.platform.problems;

import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.problems.dto.CreateProblemRequest;
import com.aiinterview.platform.problems.dto.ProblemDetailResponse;
import com.aiinterview.platform.problems.dto.ProblemSummaryResponse;
import com.aiinterview.platform.problems.entity.Difficulty;
import com.aiinterview.platform.problems.entity.Problem;
import com.aiinterview.platform.problems.entity.TestCase;
import com.aiinterview.platform.problems.repository.ProblemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProblemService {

    private final ProblemRepository problemRepository;

    public ProblemService(ProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProblemSummaryResponse> search(Difficulty difficulty, String tag, String company, Pageable pageable) {
        return problemRepository.search(difficulty, tag, company, pageable).map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public ProblemDetailResponse getBySlug(String slug) {
        Problem problem = problemRepository.findBySlug(slug)
                .orElseThrow(() -> ApiException.notFound("PROBLEM_NOT_FOUND", "No problem found with slug " + slug));
        return toDetail(problem);
    }

    @Transactional
    public ProblemDetailResponse create(CreateProblemRequest request) {
        if (problemRepository.existsBySlug(request.slug())) {
            throw ApiException.conflict("SLUG_TAKEN", "A problem with this slug already exists");
        }

        Problem problem = new Problem();
        problem.setSlug(request.slug());
        problem.setTitle(request.title());
        problem.setDifficulty(request.difficulty());
        problem.setDescription(request.description());
        problem.setConstraints(request.constraints());
        problem.setTags(request.tags() == null ? List.of() : request.tags());
        problem.setCompanies(request.companies() == null ? List.of() : request.companies());
        if (request.timeLimitMs() != null) problem.setTimeLimitMs(request.timeLimitMs());
        if (request.memoryLimitKb() != null) problem.setMemoryLimitKb(request.memoryLimitKb());

        List<TestCase> testCases = new ArrayList<>();
        int order = 0;
        for (var tc : request.testCases()) {
            testCases.add(new TestCase(problem, tc.input(), tc.expectedOutput(), tc.sample(), order++));
        }
        problem.setTestCases(testCases);

        problem = problemRepository.save(problem);
        return toDetail(problem);
    }

    private ProblemSummaryResponse toSummary(Problem p) {
        return new ProblemSummaryResponse(p.getId(), p.getSlug(), p.getTitle(), p.getDifficulty(), p.getTags(), p.getCompanies());
    }

    private ProblemDetailResponse toDetail(Problem p) {
        List<ProblemDetailResponse.SampleTestCase> samples = p.getTestCases().stream()
                .filter(TestCase::isSample)
                .sorted((a, b) -> Integer.compare(a.getDisplayOrder(), b.getDisplayOrder()))
                .map(tc -> new ProblemDetailResponse.SampleTestCase(tc.getInput(), tc.getExpectedOutput()))
                .toList();

        return new ProblemDetailResponse(
                p.getId(), p.getSlug(), p.getTitle(), p.getDifficulty(), p.getDescription(), p.getConstraints(),
                p.getTags(), p.getCompanies(), p.getTimeLimitMs(), p.getMemoryLimitKb(), samples
        );
    }
}
