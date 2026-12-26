package my.cicd.micicd.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
        String status,
        String errorCode,
        String message,
        Instant timestamp,
        String path) {
}
