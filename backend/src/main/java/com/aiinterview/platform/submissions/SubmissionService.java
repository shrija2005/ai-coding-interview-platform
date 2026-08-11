package com.aiinterview.platform.submissions;

import com.aiinterview.platform.auth.entity.User;
import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.config.AppProperties;
import com.aiinterview.platform.config.RateLimiterService;
import com.aiinterview.platform.problems.entity.Problem;
import com.aiinterview.platform.problems.entity.TestCase;
import com.aiinterview.platform.problems.repository.ProblemRepository;
import com.aiinterview.platform.submissions.client.Judge0Client;
import com.aiinterview.platform.submissions.client.Judge0Language;
import com.aiinterview.platform.submissions.client.Judge0SubmissionResult;
import com.aiinterview.platform.submissions.dto.RunSubmissionRequest;
import com.aiinterview.platform.submissions.dto.SubmissionResultResponse;
import com.aiinterview.platform.submissions.entity.Submission;
import com.aiinterview.platform.submissions.entity.SubmissionStatus;
import com.aiinterview.platform.submissions.repository.SubmissionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final Judge0Client judge0Client;
    private final RateLimiterService rateLimiterService;
    private final AppProperties appProperties;

    public SubmissionService(SubmissionRepository submissionRepository,
                              ProblemRepository problemRepository,
                              Judge0Client judge0Client,
                              RateLimiterService rateLimiterService,
                              AppProperties appProperties) {
        this.submissionRepository = submissionRepository;
        this.problemRepository = problemRepository;
        this.judge0Client = judge0Client;
        this.rateLimiterService = rateLimiterService;
        this.appProperties = appProperties;
    }

    @Transactional
    public SubmissionResultResponse runOrSubmit(User user, String problemSlug, RunSubmissionRequest request, boolean isSubmit) {
        enforceRateLimit(user.getId());

        if (!Judge0Language.isSupported(request.language())) {
            throw ApiException.badRequest("UNSUPPORTED_LANGUAGE", "Language '" + request.language() + "' is not supported");
        }

        Problem problem = problemRepository.findBySlug(problemSlug)
                .orElseThrow(() -> ApiException.notFound("PROBLEM_NOT_FOUND", "No problem found with slug " + problemSlug));

        List<TestCase> testCases = isSubmit
                ? problem.getTestCases()
                : problem.getTestCases().stream().filter(TestCase::isSample).toList();

        if (testCases.isEmpty()) {
            throw ApiException.badRequest("NO_TEST_CASES", "This problem has no test cases configured yet");
        }

        Submission submission = Submission.create(user, problem, request.language(), request.sourceCode(), isSubmit);
        submission.setStatus(SubmissionStatus.RUNNING);
        submission.setTotalTests(testCases.size());
        submission = submissionRepository.save(submission);

        int languageId = Judge0Language.toJudge0Id(request.language());
        int passed = 0;
        Integer maxRuntimeMs = null;
        Integer maxMemoryKb = null;
        SubmissionStatus finalStatus = SubmissionStatus.ACCEPTED;
        String stderr = null;

        List<TestCase> orderedCases = testCases.stream()
                .sorted(Comparator.comparingInt(TestCase::getDisplayOrder))
                .toList();

        for (TestCase testCase : orderedCases) {
            Judge0SubmissionResult result = judge0Client.execute(
                    request.sourceCode(), languageId, testCase.getInput(), testCase.getExpectedOutput(),
                    problem.getTimeLimitMs(), problem.getMemoryLimitKb());

            SubmissionStatus caseStatus = mapStatus(result.status().id());

            if (caseStatus == SubmissionStatus.ACCEPTED) {
                passed++;
            } else {
                finalStatus = caseStatus;
                stderr = firstNonBlank(result.stderr(), result.compileOutput(), result.message());
                break; // stop at first failing case, matches LeetCode-style feedback
            }

            if (result.timeSeconds() != null) {
                int ms = (int) Math.round(Double.parseDouble(result.timeSeconds()) * 1000);
                maxRuntimeMs = maxRuntimeMs == null ? ms : Math.max(maxRuntimeMs, ms);
            }
            if (result.memoryKb() != null) {
                maxMemoryKb = maxMemoryKb == null ? result.memoryKb() : Math.max(maxMemoryKb, result.memoryKb());
            }
        }

        submission.setStatus(finalStatus);
        submission.setPassedTests(passed);
        submission.setRuntimeMs(maxRuntimeMs);
        submission.setMemoryKb(maxMemoryKb);
        submission.setStderr(stderr);

        return toResponse(submission);
    }

    @Transactional(readOnly = true)
    public UUID resolveProblemId(String slug) {
        return problemRepository.findBySlug(slug)
                .orElseThrow(() -> ApiException.notFound("PROBLEM_NOT_FOUND", "No problem found with slug " + slug))
                .getId();
    }

    @Transactional(readOnly = true)
    public Page<SubmissionResultResponse> history(UUID userId, UUID problemId, Pageable pageable) {
        Page<Submission> page = problemId == null
                ? submissionRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                : submissionRepository.findByUserIdAndProblemIdOrderByCreatedAtDesc(userId, problemId, pageable);
        return page.map(this::toResponse);
    }

    private void enforceRateLimit(UUID userId) {
        String key = "ratelimit:submissions:" + userId;
        boolean allowed = rateLimiterService.tryAcquire(key, appProperties.rateLimit().submissionsPerMinute(), Duration.ofMinutes(1));
        if (!allowed) {
            throw ApiException.tooManyRequests("RATE_LIMITED", "Too many submissions -- please wait before trying again");
        }
    }

    private SubmissionStatus mapStatus(int judge0StatusId) {
        return switch (judge0StatusId) {
            case 3 -> SubmissionStatus.ACCEPTED;
            case 4 -> SubmissionStatus.WRONG_ANSWER;
            case 5 -> SubmissionStatus.TIME_LIMIT_EXCEEDED;
            case 6 -> SubmissionStatus.COMPILE_ERROR;
            case 7, 8, 9, 10, 11, 12 -> SubmissionStatus.RUNTIME_ERROR;
            default -> SubmissionStatus.INTERNAL_ERROR;
        };
    }

    private String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }

    private SubmissionResultResponse toResponse(Submission s) {
        return new SubmissionResultResponse(
                s.getId(), s.getLanguage(), s.getStatus(), s.isSubmit(), s.getRuntimeMs(), s.getMemoryKb(),
                s.getPassedTests(), s.getTotalTests(), s.getStderr(), s.getCreatedAt()
        );
    }
}
