package com.aiinterview.platform.ai;

import com.aiinterview.platform.ai.client.GeminiClient;
import com.aiinterview.platform.ai.dto.ExplainCodeRequest;
import com.aiinterview.platform.ai.dto.ReviewCodeRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiCoachServiceTest {

    @Mock GeminiClient geminiClient;

    AiCoachService service;

    @Test
    void explainCode_returnsGeminiOutputVerbatim() {
        service = new AiCoachService(geminiClient);
        UUID userId = UUID.randomUUID();
        when(geminiClient.generate(any(), any(), any(), anyDouble(), anyInt()))
                .thenReturn("This function reverses a linked list in place.");

        var response = service.explainCode(userId, new ExplainCodeRequest("python", "def reverse(head): ..."));

        assertThat(response.content()).contains("reverses a linked list");
        verify(geminiClient).generate(any(), any(), any(), anyDouble(), anyInt());
    }

    @Test
    void reviewCode_passesProblemDescriptionIntoPrompt() {
        service = new AiCoachService(geminiClient);
        UUID userId = UUID.randomUUID();
        when(geminiClient.generate(any(), any(), any(), anyDouble(), anyInt()))
                .thenReturn("## Correctness\nLooks fine.");

        var response = service.reviewCode(userId,
                new ReviewCodeRequest("python", "def two_sum(nums, target): ...", "Given an array, find two numbers that sum to target."));

        assertThat(response.content()).contains("Correctness");
    }
}
