package com.aiinterview.platform.ai;

import com.aiinterview.platform.ai.client.GeminiClient;
import com.aiinterview.platform.ai.dto.AiTextResponse;
import com.aiinterview.platform.ai.dto.ExplainCodeRequest;
import com.aiinterview.platform.ai.dto.ReviewCodeRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AiCoachService {

    private final GeminiClient geminiClient;

    public AiCoachService(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    public AiTextResponse explainCode(UUID userId, ExplainCodeRequest request) {
        String userMessage = AiPrompts.explainCodeUserMessage(request.language(), request.sourceCode());
        String result = geminiClient.generate(userId, AiPrompts.EXPLAIN_CODE_SYSTEM, userMessage, 0.3, 512);
        return new AiTextResponse(result);
    }

    public AiTextResponse reviewCode(UUID userId, ReviewCodeRequest request) {
        String userMessage = AiPrompts.reviewCodeUserMessage(request.language(), request.sourceCode(), request.problemDescription());
        String result = geminiClient.generate(userId, AiPrompts.REVIEW_CODE_SYSTEM, userMessage, 0.4, 800);
        return new AiTextResponse(result);
    }

    public AiTextResponse explainComplexity(UUID userId, ExplainCodeRequest request) {
        String userMessage = AiPrompts.complexityUserMessage(request.language(), request.sourceCode());
        String result = geminiClient.generate(userId, AiPrompts.COMPLEXITY_SYSTEM, userMessage, 0.2, 400);
        return new AiTextResponse(result);
    }

    public AiTextResponse generateEdgeCases(UUID userId, ReviewCodeRequest request) {
        String userMessage = AiPrompts.edgeCasesUserMessage(request.language(), request.sourceCode(), request.problemDescription());
        String result = geminiClient.generate(userId, AiPrompts.EDGE_CASES_SYSTEM, userMessage, 0.5, 500);
        return new AiTextResponse(result);
    }
}
