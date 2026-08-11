package com.aiinterview.platform.submissions.client;

import java.util.Map;

/**
 * Maps our platform's language identifiers to Judge0 CE language IDs.
 * See https://github.com/judge0/judge0 for the full, versioned list -- these
 * are the IDs for the commonly used stable releases of each toolchain.
 */
public final class Judge0Language {

    private static final Map<String, Integer> LANGUAGE_TO_JUDGE0_ID = Map.of(
            "java", 91,       // Java (JDK 17.0.6)
            "python", 92,     // Python (3.11.2)
            "cpp", 54,        // C++ (GCC 9.2.0)
            "javascript", 93, // JavaScript (Node.js 18.15.0)
            "typescript", 94, // TypeScript (5.0.3)
            "go", 95,         // Go (1.18.5)
            "rust", 73        // Rust (1.40.0)
    );

    private Judge0Language() {}

    public static int toJudge0Id(String language) {
        Integer id = LANGUAGE_TO_JUDGE0_ID.get(language.toLowerCase());
        if (id == null) {
            throw new IllegalArgumentException("Unsupported language: " + language);
        }
        return id;
    }

    public static boolean isSupported(String language) {
        return LANGUAGE_TO_JUDGE0_ID.containsKey(language.toLowerCase());
    }
}
