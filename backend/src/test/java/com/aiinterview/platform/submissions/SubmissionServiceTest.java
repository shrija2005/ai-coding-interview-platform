package com.aiinterview.platform.submissions;

import com.aiinterview.platform.auth.entity.User;
import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.config.AppProperties;
import com.aiinterview.platform.config.RateLimiterService;
import com.aiinterview.platform.problems.entity.Difficulty;
import com.aiinterview.platform.problems.entity.Problem;
import com.aiinterview.platform.problems.entity.TestCase;
import com.aiinterview.platform.problems.repository.ProblemRepository;
import com.aiinterview.platform.submissions.client.Judge0Client;
import com.aiinterview.platform.submissions.client.Judge0SubmissionResult;
import com.aiinterview.platform.submissions.dto.RunSubmissionRequest;
import com.aiinterview.platform.submissions.entity.SubmissionStatus;
import com.aiinterview.platform.submissions.repository.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock SubmissionRepository submissionRepository;
    @Mock ProblemRepository problemRepository;
    @Mock Judge0Client judge0Client;
    @Mock RateLimiterService rateLimiterService;

    private SubmissionService newService() {
        AppProperties.RateLimit rateLimit = new AppProperties.RateLimit(10);
        AppProperties appProperties = new AppProperties(null, null, null, rateLimit, null);
        return new SubmissionService(submissionRepository, problemRepository, judge0Client, rateLimiterService, appProperties);
    }

    @Test
    void runOrSubmit_throwsTooManyRequests_whenRateLimited() {
        when(rateLimiterService.tryAcquire(anyString(), anyInt(), any(Duration.class))).thenReturn(false);

        SubmissionService service = newService();
        User user = userWithId();
        RunSubmissionRequest request = new RunSubmissionRequest("python", "print('hi')");

        assertThatThrownBy(() -> service.runOrSubmit(user, "two-sum", request, false))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Too many submissions");

        verifyNoInteractions(judge0Client);
    }

    @Test
    void runOrSubmit_throwsBadRequest_forUnsupportedLanguage() {
        when(rateLimiterService.tryAcquire(anyString(), anyInt(), any(Duration.class))).thenReturn(true);

        SubmissionService service = newService();
        User user = userWithId();
        RunSubmissionRequest request = new RunSubmissionRequest("cobol", "IDENTIFICATION DIVISION.");

        assertThatThrownBy(() -> service.runOrSubmit(user, "two-sum", request, false))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("not supported");
    }

    @Test
    void runOrSubmit_marksAccepted_whenAllSampleCasesPass() {
        when(rateLimiterService.tryAcquire(anyString(), anyInt(), any(Duration.class))).thenReturn(true);

        Problem problem = problemWithSampleTestCase();
        when(problemRepository.findBySlug("two-sum")).thenReturn(Optional.of(problem));
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Judge0SubmissionResult accepted = new Judge0SubmissionResult(
                "tok", "3", null, null, null,
                new Judge0SubmissionResult.Judge0Status(3, "Accepted"), "0.01", 1024);
        when(judge0Client.execute(any(), anyInt(), any(), any(), anyInt(), anyInt())).thenReturn(accepted);

        SubmissionService service = newService();
        User user = userWithId();
        RunSubmissionRequest request = new RunSubmissionRequest("python", "print(3)");

        var response = service.runOrSubmit(user, "two-sum", request, false);

        assertThat(response.status()).isEqualTo(SubmissionStatus.ACCEPTED);
        assertThat(response.passedTests()).isEqualTo(1);
    }

    private Problem problemWithSampleTestCase() {
        Problem problem = new Problem();
        setField(problem, "id", UUID.randomUUID());
        problem.setSlug("two-sum");
        problem.setDifficulty(Difficulty.EASY);
        TestCase testCase = new TestCase(problem, "1 2", "3", true, 0);
        problem.setTestCases(List.of(testCase));
        return problem;
    }

    private User userWithId() {
        User user = User.createLocal("user@example.com", "hashed", "verify-token");
        setField(user, "id", UUID.randomUUID());
        return user;
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
