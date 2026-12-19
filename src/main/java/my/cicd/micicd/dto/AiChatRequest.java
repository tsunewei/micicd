package my.cicd.micicd.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class AiChatRequest {

    @NotBlank
    @Size(max = 10000)
    private String prompt;

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
