package com.aiinterview.platform.problems;

import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.problems.dto.CreateProblemRequest;
import com.aiinterview.platform.problems.entity.Difficulty;
import com.aiinterview.platform.problems.entity.Problem;
import com.aiinterview.platform.problems.repository.ProblemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProblemServiceTest {

    @Mock ProblemRepository problemRepository;

    @InjectMocks ProblemService problemService;

    @Test
    void getBySlug_throwsNotFound_whenProblemMissing() {
        when(problemRepository.findBySlug("missing-slug")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> problemService.getBySlug("missing-slug"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("missing-slug");
    }

    @Test
    void getBySlug_returnsOnlySampleTestCases() {
        Problem problem = problemWithSlug("two-sum");
        when(problemRepository.findBySlug("two-sum")).thenReturn(Optional.of(problem));

        var response = problemService.getBySlug("two-sum");

        assertThat(response.slug()).isEqualTo("two-sum");
        assertThat(response.sampleTestCases()).isEmpty(); // no test cases attached in this fixture
    }

    @Test
    void create_throwsConflict_whenSlugAlreadyExists() {
        when(problemRepository.existsBySlug("two-sum")).thenReturn(true);

        var request = new CreateProblemRequest(
                "two-sum", "Two Sum", Difficulty.EASY, "desc", null,
                List.of("arrays"), List.of("google"), null, null,
                List.of(new CreateProblemRequest.TestCaseRequest("1 2", "3", true))
        );

        assertThatThrownBy(() -> problemService.create(request))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("already exists");

        verify(problemRepository, never()).save(any());
    }

    private Problem problemWithSlug(String slug) {
        Problem problem = new Problem();
        setField(problem, "id", UUID.randomUUID());
        problem.setSlug(slug);
        problem.setTitle("Two Sum");
        problem.setDifficulty(Difficulty.EASY);
        problem.setDescription("desc");
        problem.setTags(List.of("arrays"));
        problem.setCompanies(List.of("google"));
        return problem;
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
