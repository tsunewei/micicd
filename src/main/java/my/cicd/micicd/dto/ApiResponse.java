package my.cicd.micicd.dto;

import java.time.Instant;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(String status, String message, Instant timestamp, T data) {

	public static <T> ApiResponse<T> success(String message, T data) {
		return new ApiResponse<>("OK", message, Instant.now(), data);
	}
}
