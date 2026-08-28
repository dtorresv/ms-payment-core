package com.payments.core.config.error;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "Standard error payload returned by the API")
public record ApiErrorResponse(String code,
                               String message,
                               String path,
                               List<String> details,
                               OffsetDateTime timestamp) {

    public static ApiErrorResponse of(ErrorCode errorCode, String path) {
        return new ApiErrorResponse(errorCode.getCode(), errorCode.getMessage(), path, List.of(),
                OffsetDateTime.now());
    }

    public static ApiErrorResponse of(ErrorCode errorCode, String path, List<String> details) {
        return new ApiErrorResponse(errorCode.getCode(), errorCode.getMessage(), path, details,
                OffsetDateTime.now());
    }
}
