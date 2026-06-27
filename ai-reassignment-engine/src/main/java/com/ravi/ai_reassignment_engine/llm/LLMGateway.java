package com.ravi.ai_reassignment_engine.llm;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class LLMGateway {

    @Value("${llm.model}")
    private String model;

    @Value("${llm.base-url}")
    private String baseUrl;

    @Value("${llm.api-key:}")
    private String apiKey;

    @Value("${llm.timeout-seconds:30}")
    private int timeoutSeconds;

    private final RestClient http;

    public LLMGateway() {
        this.http = RestClient.builder()
                .requestInitializer(request ->
                        request.getHeaders().setContentType(MediaType.APPLICATION_JSON))
                .build();
    }

    /**
     * Sends prompt to Ollama and returns the raw text response.
     * Throws RuntimeException on any failure — caller handles fallback.
     */
    public String callLLM(String prompt) {
        String url = baseUrl + "/v1/chat/completions";
        log.debug("Calling LLM at {} with model {}", url, model);

        var body = Map.of(
                "model", model,
                "messages", List.of(Map.of(
                        "role", "user",
                        "content", prompt)),
                "stream", false
        );

        var resp = http.post()
                .uri(url)
                .header("Authorization", "Bearer " + apiKey)
                .body(body)
                .retrieve()
                .body(Map.class);

        try {
            var choices = (List<?>) resp.get("choices");
            var message = (Map<?, ?>) ((Map<?, ?>) choices.get(0)).get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse LLM response", e);
        }
    }
}
