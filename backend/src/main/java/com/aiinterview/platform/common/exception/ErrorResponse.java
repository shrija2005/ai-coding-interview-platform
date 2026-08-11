package com.aiinterview.platform.common.exception;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(ErrorBody error) {

    public record ErrorBody(String code, String message, List<String> details, Instant timestamp) {}

    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(new ErrorBody(code, message, List.of(), Instant.now()));
    }

    public static ErrorResponse of(String code, String message, List<String> details) {
        return new ErrorResponse(new ErrorBody(code, message, details, Instant.now()));
    }
}
