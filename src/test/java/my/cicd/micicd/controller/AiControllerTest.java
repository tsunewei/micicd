package my.cicd.micicd.controller;

import my.cicd.micicd.dto.AiChatResponse;
import my.cicd.micicd.service.GeminiChatService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.assertj.core.api.Assertions.assertThat;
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

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @BeforeEach
    void captureStdout() {
        originalOut = System.out;
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStdout() {
        System.setOut(originalOut);
    }

    /**
     * 驗收條件：正常流程能順利完成且回傳預期狀態碼。
     * 同時驗證 println 輸出已改為 "789"（非舊值 "123"）。
     */
    @Test
    void chatReturns200AndPrints789() throws Exception {
        when(geminiChatService.generateReply("Hello"))
                .thenReturn(new AiChatResponse("gemini-pro", "Hi there!"));

        mockMvc.perform(post("/api/v1/ai/chat")
                        .contentType("application/json")
                        .content("{\"prompt\":\"Hello\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"))
                .andExpect(jsonPath("$.message").value("生成成功"))
                .andExpect(jsonPath("$.data.reply").value("Hi there!"));

        assertThat(outContent.toString()).contains("789");
        assertThat(outContent.toString()).doesNotContain("123");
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
}
