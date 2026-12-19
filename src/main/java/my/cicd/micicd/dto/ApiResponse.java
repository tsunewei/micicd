package my.cicd.micicd.dto;

import java.time.Instant;

public record ApiResponse(String status, String message, Instant timestamp) {
}
