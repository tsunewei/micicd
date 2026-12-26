package my.cicd.micicd.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class PromptAnalyzeRequest {

    @NotBlank(message = "ERR_INVALID_PROMPT: requestId must not be blank")
    private String requestId;

    @NotBlank(message = "ERR_INVALID_PROMPT: prompt must not be blank")
    @Size(max = 4000, message = "ERR_INVALID_PROMPT: prompt must not exceed 4000 characters")
    private String prompt;

    @NotBlank(message = "ERR_INVALID_PROMPT: modelTier must not be blank")
    private String modelTier;

    @NotNull(message = "ERR_INVALID_PROMPT: maxOutputTokens is required")
    @Min(value = 1, message = "ERR_INVALID_PROMPT: maxOutputTokens must be between 1 and 2048")
    @Max(value = 2048, message = "ERR_INVALID_PROMPT: maxOutputTokens must be between 1 and 2048")
    private Integer maxOutputTokens;

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getModelTier() {
        return modelTier;
    }

    public void setModelTier(String modelTier) {
        this.modelTier = modelTier;
    }

    public Integer getMaxOutputTokens() {
        return maxOutputTokens;
    }

    public void setMaxOutputTokens(Integer maxOutputTokens) {
        this.maxOutputTokens = maxOutputTokens;
    }
}
