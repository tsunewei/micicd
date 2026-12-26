package my.cicd.micicd.dto;

import java.util.Set;
import java.util.stream.Collectors;

import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptAnalyzeRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void acceptsValidRequestAndTokenBoundaries() {
        assertTrue(validator.validate(validRequest("ping", 1)).isEmpty());
        assertTrue(validator.validate(validRequest("ping", 2048)).isEmpty());
        assertTrue(validator.validate(validRequest("p".repeat(4000), 512)).isEmpty());
    }

    @Test
    void rejectsBlankAndOversizedPrompt() {
        assertTrue(violatedProperties(validRequest("   ", 512)).contains("prompt"));
        assertTrue(violatedProperties(validRequest("p".repeat(4001), 512)).contains("prompt"));
    }

    @Test
    void requiresRequestIdAndModelTier() {
        PromptAnalyzeRequest request = validRequest("ping", 512);
        request.setRequestId(" ");
        request.setModelTier("");

        assertEquals(Set.of("requestId", "modelTier"), violatedProperties(request));
    }

    @Test
    void rejectsMissingOrOutOfRangeMaxOutputTokens() {
        PromptAnalyzeRequest request = validRequest("ping", null);
        assertTrue(violatedProperties(request).contains("maxOutputTokens"));

        request.setMaxOutputTokens(0);
        assertTrue(violatedProperties(request).contains("maxOutputTokens"));

        request.setMaxOutputTokens(2049);
        assertTrue(violatedProperties(request).contains("maxOutputTokens"));
    }

    private static PromptAnalyzeRequest validRequest(String prompt, Integer maxOutputTokens) {
        PromptAnalyzeRequest request = new PromptAnalyzeRequest();
        request.setRequestId("req-test-1");
        request.setPrompt(prompt);
        request.setModelTier("fast");
        request.setMaxOutputTokens(maxOutputTokens);
        return request;
    }

    private static Set<String> violatedProperties(PromptAnalyzeRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}