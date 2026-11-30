package com.startupheroes_experimental.courier_tracking.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.time.Instant;
import java.util.Map;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseBody(
        String time,
        Integer status,
        String error,
        String message,
        Map<String, String> validationErrors
) {
    public ErrorResponseBody {
        if (time == null) {
            time = Instant.now().toString();
        }
    }
}
