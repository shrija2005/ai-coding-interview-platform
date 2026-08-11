package com.aiinterview.platform.interviews;

import com.aiinterview.platform.ai.client.GeminiClient;
import com.aiinterview.platform.auth.entity.User;
import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.interviews.dto.InterviewSessionResponse;
import com.aiinterview.platform.interviews.dto.InterviewTurnResponse;
import com.aiinterview.platform.interviews.entity.*;
import com.aiinterview.platform.interviews.repository.InterviewSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class InterviewService {

    private static final Pattern COMM_SCORE = Pattern.compile("Communication Score:\\s*(\\d+)");
    private static final Pattern TECH_SCORE = Pattern.compile("Technical Score:\\s*(\\d+)");
    private static final int MAX_TURNS_BEFORE_AUTO_WRAP = 8;

    private final InterviewSessionRepository sessionRepository;
    private final GeminiClient geminiClient;

    public InterviewService(InterviewSessionRepository sessionRepository, GeminiClient geminiClient) {
        this.sessionRepository = sessionRepository;
        this.geminiClient = geminiClient;
    }

    @Transactional
    public InterviewSessionResponse start(User user, InterviewMode mode) {
        InterviewSession session = InterviewSession.start(user, mode);

        String openingQuestion = geminiClient.generate(
                user.getId(),
                InterviewPrompts.systemPreamble(mode),
                InterviewPrompts.openingQuestionInstruction(),
                0.6, 200
        );

        session.getTurns().add(new InterviewTurn(session, TurnRole.INTERVIEWER, openingQuestion));
        session = sessionRepository.save(session);

        return toResponse(session);
    }

    @Transactional
    public InterviewSessionResponse submitAnswer(User user, UUID sessionId, String answer) {
        InterviewSession session = getOwnedSession(user, sessionId);

        if (session.getStatus() != InterviewStatus.IN_PROGRESS) {
            throw ApiException.badRequest("INTERVIEW_ALREADY_ENDED", "This interview session has already ended");
        }

        session.getTurns().add(new InterviewTurn(session, TurnRole.CANDIDATE, answer));

        if (countCandidateTurns(session) >= MAX_TURNS_BEFORE_AUTO_WRAP) {
            return end(user, sessionId);
        }

        // Build the prompt from turns *before* this answer was appended, then pass the answer
        // separately, so the transcript isn't duplicated in the prompt text.
        String history = InterviewPrompts.transcriptForNextQuestion(
                session.getTurns().subList(0, session.getTurns().size() - 1), answer);

        String nextQuestion = geminiClient.generate(
                user.getId(), InterviewPrompts.systemPreamble(session.getMode()), history, 0.6, 200);

        session.getTurns().add(new InterviewTurn(session, TurnRole.INTERVIEWER, nextQuestion));

        return toResponse(session);
    }

    @Transactional
    public InterviewSessionResponse end(User user, UUID sessionId) {
        InterviewSession session = getOwnedSession(user, sessionId);

        if (session.getStatus() == InterviewStatus.IN_PROGRESS) {
            String transcript = InterviewPrompts.transcriptForFeedback(session.getTurns());
            String feedbackRaw = geminiClient.generate(
                    user.getId(), InterviewPrompts.feedbackSystem(), transcript, 0.3, 500);

            session.setCommunicationScore(extractScore(COMM_SCORE, feedbackRaw));
            session.setTechnicalScore(extractScore(TECH_SCORE, feedbackRaw));
            session.setFeedback(feedbackRaw);
            session.setStatus(InterviewStatus.COMPLETED);
            session.setEndedAt(java.time.Instant.now());
        }

        return toResponse(session);
    }

    @Transactional(readOnly = true)
    public InterviewSessionResponse get(User user, UUID sessionId) {
        return toResponse(getOwnedSession(user, sessionId));
    }

    private InterviewSession getOwnedSession(User user, UUID sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> ApiException.notFound("INTERVIEW_NOT_FOUND", "Interview session not found"));
        if (!session.getUser().getId().equals(user.getId())) {
            throw ApiException.forbidden("NOT_YOUR_INTERVIEW", "This interview session does not belong to you");
        }
        return session;
    }

    private long countCandidateTurns(InterviewSession session) {
        return session.getTurns().stream().filter(t -> t.getRole() == TurnRole.CANDIDATE).count();
    }

    private Integer extractScore(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private InterviewSessionResponse toResponse(InterviewSession session) {
        List<InterviewTurnResponse> turns = session.getTurns().stream()
                .map(t -> new InterviewTurnResponse(t.getRole(), t.getContent(), t.getCreatedAt()))
                .toList();

        return new InterviewSessionResponse(
                session.getId(), session.getMode(), session.getStatus(), turns,
                session.getFeedback(), session.getCommunicationScore(), session.getTechnicalScore()
        );
    }
}
