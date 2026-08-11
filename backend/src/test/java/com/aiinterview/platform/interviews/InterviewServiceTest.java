package com.aiinterview.platform.interviews;

import com.aiinterview.platform.ai.client.GeminiClient;
import com.aiinterview.platform.auth.entity.User;
import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.interviews.entity.InterviewMode;
import com.aiinterview.platform.interviews.entity.InterviewSession;
import com.aiinterview.platform.interviews.entity.InterviewStatus;
import com.aiinterview.platform.interviews.repository.InterviewSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewServiceTest {

    @Mock InterviewSessionRepository sessionRepository;
    @Mock GeminiClient geminiClient;

    InterviewService service;

    @Test
    void start_createsSessionWithOpeningQuestionFromAi() {
        service = new InterviewService(sessionRepository, geminiClient);
        User user = userWithId();
        when(geminiClient.generate(any(), any(), any(), anyDouble(), anyInt()))
                .thenReturn("Tell me about a time you disagreed with a teammate.");
        when(sessionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.start(user, InterviewMode.BEHAVIORAL);

        assertThat(response.turns()).hasSize(1);
        assertThat(response.turns().get(0).content()).contains("disagreed with a teammate");
        assertThat(response.status()).isEqualTo(InterviewStatus.IN_PROGRESS);
    }

    @Test
    void submitAnswer_throwsForbidden_whenSessionBelongsToAnotherUser() {
        service = new InterviewService(sessionRepository, geminiClient);
        User owner = userWithId();
        User intruder = userWithId();

        InterviewSession session = InterviewSession.start(owner, InterviewMode.TECHNICAL);
        UUID sessionId = UUID.randomUUID();
        setField(session, "id", sessionId);
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> service.submitAnswer(intruder, sessionId, "my answer"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("does not belong to you");
    }

    @Test
    void submitAnswer_throwsBadRequest_whenSessionAlreadyEnded() {
        service = new InterviewService(sessionRepository, geminiClient);
        User user = userWithId();

        InterviewSession session = InterviewSession.start(user, InterviewMode.TECHNICAL);
        session.setStatus(InterviewStatus.COMPLETED);
        UUID sessionId = UUID.randomUUID();
        setField(session, "id", sessionId);
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> service.submitAnswer(user, sessionId, "my answer"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("already ended");
    }

    private User userWithId() {
        User user = User.createLocal("candidate@example.com", "hashed", "verify-token");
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
