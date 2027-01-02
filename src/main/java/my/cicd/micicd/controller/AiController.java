package my.cicd.micicd.controller;

import javax.validation.Valid;
import my.cicd.micicd.dto.AiChatRequest;
import my.cicd.micicd.dto.AiChatResponse;
import my.cicd.micicd.dto.ApiResponse;
import my.cicd.micicd.service.GeminiChatService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final GeminiChatService geminiChatService;

    public AiController(GeminiChatService geminiChatService) {
        this.geminiChatService = geminiChatService;
    }

    @PostMapping("/chat")
    public ApiResponse<AiChatResponse> chat(@Valid @RequestBody AiChatRequest request) {
        return ApiResponse.success("生成成功", geminiChatService.generateReply(request.getPrompt()));
    }

    @PostMapping("/adducer")
    public ApiResponse<AiChatResponse> adducer(@Valid @RequestBody AiChatRequest request) {
        String enrichedPrompt = "請提供支持以下主張的論據：" + request.getPrompt();
        return ApiResponse.success("論據生成成功", geminiChatService.generateReply(enrichedPrompt));
    }
}
