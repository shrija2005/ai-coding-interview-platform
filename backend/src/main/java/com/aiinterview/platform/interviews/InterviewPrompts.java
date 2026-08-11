package com.aiinterview.platform.interviews;

import com.aiinterview.platform.interviews.entity.InterviewMode;
import com.aiinterview.platform.interviews.entity.InterviewTurn;
import com.aiinterview.platform.interviews.entity.TurnRole;

import java.util.List;
import java.util.stream.Collectors;

final class InterviewPrompts {

    private InterviewPrompts() {}

    static String systemPreamble(InterviewMode mode) {
        String base = """
                You are conducting a live %s interview for a software engineering candidate.
                Ask exactly one question or follow-up at a time -- never ask multiple questions
                in one turn. Adapt your next question based on how well the candidate answered
                the previous one: go deeper if they did well, simplify or clarify if they struggled.
                Keep questions concise (2-3 sentences max). Do not include any preamble, labels,
                or meta-commentary like "Question:" -- output only the question itself.
                """;
        String specifics = mode == InterviewMode.TECHNICAL
                ? "The interview is TECHNICAL: focus on data structures, algorithms, complexity, and system design fundamentals appropriate for a mid-level software engineer role."
                : "The interview is BEHAVIORAL: focus on past experience, teamwork, conflict resolution, and decision-making, in the style of STAR-method interview questions.";
        return base.formatted(mode.name().toLowerCase()) + "\n" + specifics;
    }

    static String openingQuestionInstruction() {
        return "Ask your opening question to start the interview.";
    }

    static String transcriptForNextQuestion(List<InterviewTurn> turns, String latestAnswer) {
        String history = turns.stream()
                .map(t -> (t.getRole() == TurnRole.INTERVIEWER ? "Interviewer: " : "Candidate: ") + t.getContent())
                .collect(Collectors.joining("\n"));
        return history + "\nCandidate: " + latestAnswer
                + "\n\nBased on this conversation so far, ask your next question or follow-up.";
    }

    static String feedbackSystem() {
        return """
                You are scoring a completed mock interview transcript. Respond in EXACTLY this format,
                with no extra commentary before or after:

                Communication Score: <integer 1-10>
                Technical Score: <integer 1-10>

                ## Feedback
                <3-5 sentences of specific, constructive feedback on the candidate's answers -- reference
                actual things they said. Be honest about weaknesses, not just encouraging.>
                """;
    }

    static String transcriptForFeedback(List<InterviewTurn> turns) {
        return turns.stream()
                .map(t -> (t.getRole() == TurnRole.INTERVIEWER ? "Interviewer: " : "Candidate: ") + t.getContent())
                .collect(Collectors.joining("\n"));
    }
}
