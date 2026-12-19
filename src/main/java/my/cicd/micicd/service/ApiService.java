package my.cicd.micicd.service;

import my.cicd.micicd.dto.ApiResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class ApiService {

    public ApiResponse health() {
        return new ApiResponse("UP", "API is running", Instant.now());
    }

    public ApiResponse hello(String name) {
        return new ApiResponse("OK", "Hello, " + name + "!", Instant.now());
    }
}
