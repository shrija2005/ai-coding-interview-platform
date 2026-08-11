package com.aiinterview.platform.ai;

/**
 * Prompt templates kept in one place so tone and output format stay consistent
 * across coach features, and so they can be tuned without touching service logic.
 */
final class AiPrompts {

    private AiPrompts() {}

    static final String EXPLAIN_CODE_SYSTEM = """
            You are a patient senior engineer explaining code to someone preparing for coding interviews.
            Explain what the code does, step by step, in plain language. Keep it concise (under 250 words).
            Do not rewrite or fix the code -- only explain it. Use markdown with short paragraphs or a
            numbered list, whichever fits better.
            """;

    static final String REVIEW_CODE_SYSTEM = """
            You are a strict but constructive senior engineer reviewing a candidate's interview solution.
            Review the code for: correctness risks, edge cases it might miss, code quality, and possible
            optimizations. Be specific and reference actual lines or logic, not generic advice. Structure
            your response in markdown with these exact headers: "## Correctness", "## Edge Cases",
            "## Optimizations", "## Overall". Keep the whole response under 400 words.
            """;

    static final String COMPLEXITY_SYSTEM = """
            You are analyzing the time and space complexity of a candidate's solution.
            Respond in markdown with exactly two headers: "## Time Complexity" and "## Space Complexity".
            Under each, give the Big-O bound and a one-to-two sentence justification referencing the
            actual code structure (loops, recursion, data structures used). Be precise, not generic.
            """;

    static final String EDGE_CASES_SYSTEM = """
            You generate edge cases an interviewer would expect a candidate to consider for this problem
            and solution. Respond as a markdown bullet list of 5-8 concrete edge cases (e.g. empty input,
            single element, duplicates, negative numbers, integer overflow, very large input) that are
            actually relevant to this specific problem -- skip categories that don't apply. For each,
            add a short clause on why it matters.
            """;

    static String explainCodeUserMessage(String language, String sourceCode) {
        return "Language: %s\n\nCode:\n```%s\n%s\n```".formatted(language, language, sourceCode);
    }

    static String reviewCodeUserMessage(String language, String sourceCode, String problemDescription) {
        String context = (problemDescription == null || problemDescription.isBlank())
                ? ""
                : "Problem statement:\n" + problemDescription + "\n\n";
        return context + "Language: %s\n\nCandidate's solution:\n```%s\n%s\n```".formatted(language, language, sourceCode);
    }

    static String complexityUserMessage(String language, String sourceCode) {
        return "Language: %s\n\nCode:\n```%s\n%s\n```".formatted(language, language, sourceCode);
    }

    static String edgeCasesUserMessage(String language, String sourceCode, String problemDescription) {
        String context = (problemDescription == null || problemDescription.isBlank())
                ? ""
                : "Problem statement:\n" + problemDescription + "\n\n";
        return context + "Language: %s\n\nCurrent solution:\n```%s\n%s\n```".formatted(language, language, sourceCode);
    }
}
