package my.cicd.micicd.controller;

import my.cicd.micicd.dto.AiChatResponse;
import my.cicd.micicd.service.GeminiChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GeminiChatService geminiChatService;

    /**
     * 驗收條件：正常流程能順利完成且回傳預期狀態碼。
     */
    @Test
    void chatReturns200WithGeneratedReply() throws Exception {
        when(geminiChatService.generateReply("Hello"))
                .thenReturn(new AiChatResponse("gemini-pro", "Hi there!"));

        mockMvc.perform(post("/api/v1/ai/chat")
                        .contentType("application/json")
                        .content("{\"prompt\":\"Hello\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"))
                .andExpect(jsonPath("$.message").value("生成成功"))
                .andExpect(jsonPath("$.data.reply").value("Hi there!"));
    }

    /**
     * 驗收條件：輸入異常資料時顯示清楚的錯誤提示。
     */
    @Test
    void chatReturns400WhenPromptIsBlank() throws Exception {
        mockMvc.perform(post("/api/v1/ai/chat")
                        .contentType("application/json")
                        .content("{\"prompt\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.path").value("/api/v1/ai/chat"));
    }

    /**
     * 驗收條件：正常流程能順利完成且回傳預期狀態碼（adducer）。
     */
    @Test
    void adducerReturns200WithGeneratedReply() throws Exception {
        when(geminiChatService.generateReply("請提供支持以下主張的論據：AI 可提升開發效率"))
                .thenReturn(new AiChatResponse("gemini-pro", "一、... 二、..."));

        mockMvc.perform(post("/api/v1/ai/adducer")
                        .contentType("application/json")
                        .content("{\"prompt\":\"AI 可提升開發效率\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"))
                .andExpect(jsonPath("$.message").value("論據生成成功"))
                .andExpect(jsonPath("$.data.reply").value("一、... 二、..."));
    }

    /**
     * 驗收條件：輸入異常資料時顯示清楚的錯誤提示（adducer）。
     */
    @Test
    void adducerReturns400WhenPromptIsBlank() throws Exception {
        mockMvc.perform(post("/api/v1/ai/adducer")
                        .contentType("application/json")
                        .content("{\"prompt\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.path").value("/api/v1/ai/adducer"));
    }
}
