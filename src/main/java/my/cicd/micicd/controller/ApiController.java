package my.cicd.micicd.controller;

import my.cicd.micicd.dto.ApiResponse;
import my.cicd.micicd.service.ApiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ApiController {

    private final ApiService apiService;

    public ApiController(ApiService apiService) {
    	
        this.apiService = apiService;
    }

    @GetMapping("/health")
    public ApiResponse health() {
        return apiService.health();
    }

    @GetMapping("/hello")
    public ApiResponse hello(@RequestParam(defaultValue = "World") String name) {
        return apiService.hello(name);
    }
}
