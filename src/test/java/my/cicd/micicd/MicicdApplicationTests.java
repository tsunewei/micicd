package my.cicd.micicd;

import my.cicd.micicd.controller.AiController;
import my.cicd.micicd.dto.AiChatResponse;
import my.cicd.micicd.service.GeminiChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AiController.class)
class MicicdApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private GeminiChatService geminiChatService;

	@Test
	void aiChatReturnsGeneratedReply() throws Exception {
		when(geminiChatService.generateReply("Say hello"))
				.thenReturn(new AiChatResponse("test-model", "Hello!"));

		mockMvc.perform(post("/api/v1/ai/chat")
					.contentType("application/json")
					.content("{\"prompt\":\"Say hello\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("OK"))
				.andExpect(jsonPath("$.message").value("生成成功"))
				.andExpect(jsonPath("$.data.model").value("test-model"))
				.andExpect(jsonPath("$.data.reply").value("Hello!"));

		verify(geminiChatService).generateReply("Say hello");
	}

	@Test
	void aiChatRejectsBlankPrompt() throws Exception {
		mockMvc.perform(post("/api/v1/ai/chat")
					.contentType("application/json")
					.content("{\"prompt\":\"   \"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.path").value("/api/v1/ai/chat"));
	}

	@Test
	void aiChatRejectsMissingPrompt() throws Exception {
		mockMvc.perform(post("/api/v1/ai/chat")
					.contentType("application/json")
					.content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.path").value("/api/v1/ai/chat"));

		verifyNoInteractions(geminiChatService);
	}

}
