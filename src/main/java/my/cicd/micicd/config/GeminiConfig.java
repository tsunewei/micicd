package my.cicd.micicd.config;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfig {

    @Bean(destroyMethod = "close")
    public Client geminiClient(
            @Value("${gemini.api-key:}") String apiKey,
            @Value("${gemini.timeout-seconds:30}") int timeoutSeconds) {
        return Client.builder()
                .apiKey(apiKey)
                .httpOptions(HttpOptions.builder().timeout(timeoutSeconds * 1000).build())
                .build();
    }
}
