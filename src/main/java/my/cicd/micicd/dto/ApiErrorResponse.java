package my.cicd.micicd.dto;

import java.time.Instant;

public record ApiErrorResponse(String status, String message, Instant timestamp, String path) {
}
