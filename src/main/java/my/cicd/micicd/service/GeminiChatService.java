package my.cicd.micicd.service;

import com.google.genai.Client;
import com.google.genai.errors.ApiException;
import com.google.genai.types.GenerateContentResponse;
import my.cicd.micicd.dto.AiChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class GeminiChatService {

    private static final Logger log = LoggerFactory.getLogger(GeminiChatService.class);

    private final Client client;
    private final String apiKey;
    private final String model;

    public GeminiChatService(
            Client client,
            @Value("${gemini.api-key:}") String apiKey,
            @Value("${gemini.model:gemini-4-hydrogen}") String model) {
        this.client = client;
        this.apiKey = apiKey;
        this.model = model;
    }

    public AiChatResponse generateReply(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new my.cicd.micicd.exception.ApiException(HttpStatus.BAD_GATEWAY,
                    "AI provider is not configured");
        }

        long startedAt = System.nanoTime();
        try {
            GenerateContentResponse response = client.models.generateContent(model, prompt, null);
            log.info("Gemini request completed: model={}, status=success, durationMs={}",
                    model, elapsedMillis(startedAt));
            return new AiChatResponse(model, response.text());
        } catch (RuntimeException exception) {
            long duration = elapsedMillis(startedAt);
            if (exception instanceof ApiException googleException && googleException.code() == 429) {
                log.warn("Gemini request rate limited: model={}, durationMs={}", model, duration);
                throw new my.cicd.micicd.exception.ApiException(HttpStatus.TOO_MANY_REQUESTS,
                        "AI provider rate limit exceeded");
            }
            log.warn("Gemini request failed: model={}, errorType={}, durationMs={}",
                    model, exception.getClass().getSimpleName(), duration);
            throw new my.cicd.micicd.exception.ApiException(HttpStatus.BAD_GATEWAY,
                    "AI provider request failed or timed out");
        }
    }

    private long elapsedMillis(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}
