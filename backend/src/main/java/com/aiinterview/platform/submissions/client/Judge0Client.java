package com.aiinterview.platform.submissions.client;

import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Base64;
import java.util.Map;
import java.util.nio.charset.StandardCharsets;

/**
 * Thin client around Judge0 CE's REST API. Submits code + one test case at a time,
 * then polls for a terminal status. Judge0 status IDs: 1=In Queue, 2=Processing,
 * 3=Accepted, 4=Wrong Answer, 5=Time Limit Exceeded, 6=Compilation Error,
 * 7-12=various runtime errors, 13=Internal Error, 14=Exec Format Error.
 */
@Component
public class Judge0Client {

    private static final Logger log = LoggerFactory.getLogger(Judge0Client.class);
    private static final int STATUS_IN_QUEUE = 1;
    private static final int STATUS_PROCESSING = 2;

    private final RestClient restClient;
    private final AppProperties properties;

    public Judge0Client(RestClient restClient, AppProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    public Judge0SubmissionResult execute(String sourceCode, int languageId, String stdin,
                                           String expectedOutput, int timeLimitMs, int memoryLimitKb) {
        String token = createSubmission(sourceCode, languageId, stdin, expectedOutput, timeLimitMs, memoryLimitKb);
        return pollForResult(token);
    }

    private String createSubmission(String sourceCode, int languageId, String stdin,
                                     String expectedOutput, int timeLimitMs, int memoryLimitKb) {
        var request = new Judge0SubmissionRequest(
                encode(sourceCode),
                languageId,
                stdin == null ? null : encode(stdin),
                expectedOutput == null ? null : encode(expectedOutput),
                timeLimitMs / 1000.0,
                memoryLimitKb
        );

        try {
            Map<?, ?> response = restClient.post()
                    .uri(properties.judge0().baseUrl() + "/submissions?base64_encoded=true&wait=false")
                    .headers(this::applyJudge0Headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(Map.class);

            Object token = response == null ? null : response.get("token");
            if (token == null) {
                throw ApiException.badRequest("JUDGE0_SUBMIT_FAILED", "Judge0 did not return a submission token");
            }
            return token.toString();
        } catch (Exception e) {
            log.error("Judge0 submission creation failed", e);
            throw ApiException.badRequest("JUDGE0_SUBMIT_FAILED", "Code execution service is unavailable");
        }
    }

    private Judge0SubmissionResult pollForResult(String token) {
        int attempts = properties.judge0().pollMaxAttempts();
        long intervalMs = properties.judge0().pollIntervalMs();

        for (int i = 0; i < attempts; i++) {
            Judge0SubmissionResult result = fetchResult(token);
            int statusId = result.status().id();
            if (statusId != STATUS_IN_QUEUE && statusId != STATUS_PROCESSING) {
                return decode(result);
            }
            sleep(intervalMs);
        }

        throw ApiException.badRequest("JUDGE0_TIMEOUT", "Code execution timed out waiting for a result");
    }

    private Judge0SubmissionResult fetchResult(String token) {
        try {
            Judge0SubmissionResult result = restClient.get()
                    .uri(properties.judge0().baseUrl() + "/submissions/" + token + "?base64_encoded=true")
                    .headers(this::applyJudge0Headers)
                    .retrieve()
                    .body(Judge0SubmissionResult.class);

            if (result == null) {
                throw ApiException.badRequest("JUDGE0_POLL_FAILED", "No response from code execution service");
            }
            return result;
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Judge0 result fetch failed", e);
            throw ApiException.badRequest("JUDGE0_POLL_FAILED", "Code execution service is unavailable");
        }
    }

    private void applyJudge0Headers(HttpHeaders headers) {
        String apiKey = properties.judge0().apiKey();
        if (apiKey != null && !apiKey.isBlank()) {
            headers.set("X-RapidAPI-Key", apiKey);
        }
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decodeField(String base64) {
        if (base64 == null) return null;
        return new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
    }

    private Judge0SubmissionResult decode(Judge0SubmissionResult r) {
        return new Judge0SubmissionResult(
                r.token(), decodeField(r.stdout()), decodeField(r.stderr()), decodeField(r.compileOutput()),
                decodeField(r.message()), r.status(), r.timeSeconds(), r.memoryKb()
        );
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ApiException.badRequest("JUDGE0_INTERRUPTED", "Code execution was interrupted");
        }
    }
}
