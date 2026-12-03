
package com.apiguardian.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OllamaService {

    private final RestClient restClient;
    private final boolean useGroq;
    private final boolean useGemini;

    public OllamaService(RestClient.Builder builder) {

        String groqKey = System.getenv("GROQ_API_KEY");
        String geminiKey = System.getenv("GEMINI_API_KEY");

        if (groqKey != null && !groqKey.isBlank()) {

            this.useGroq = true;
            this.useGemini = false;

            this.restClient = builder
                    .baseUrl("https://api.groq.com")
                    .defaultHeader("Authorization",
                            "Bearer " + groqKey.trim())
                    .build();

        } else if (geminiKey != null && !geminiKey.isBlank()) {

            this.useGroq = false;
            this.useGemini = true;

            this.restClient = builder
                    .baseUrl("https://generativelanguage.googleapis.com")
                    .defaultHeader("x-goog-api-key", geminiKey.trim())
                    .build();

        } else {

            this.useGroq = false;
            this.useGemini = false;

            this.restClient = builder
                    .baseUrl("http://localhost:11434")
                    .build();
        }
    }

    public String generateResponse(String prompt) {

        if (useGroq) {
            return generateWithGroq(prompt);
        }

        if (useGemini) {
            return generateWithGemini(prompt);
        }

        return generateWithOllama(prompt);
    }

    private String generateWithGroq(String prompt) {

        Map<String, Object> request = Map.of(
                "model", "openai/gpt-oss-20b",
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                )
        );

        Map<?, ?> response = restClient.post()
                .uri("/openai/v1/chat/completions")
                .body(request)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("Groq returned an empty response.");
        }

        List<?> choices = (List<?>) response.get("choices");

        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException("Groq returned no choices.");
        }

        Map<?, ?> choice = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) choice.get("message");

        if (message == null || message.get("content") == null) {
            throw new IllegalStateException("Groq returned empty content.");
        }

        return String.valueOf(message.get("content"));
    }

    private String generateWithOllama(String prompt) {

        Map<String, Object> request = Map.of(
                "model", "qwen2.5:3b",
                "prompt", prompt,
                "stream", false
        );

        Map<?, ?> response = restClient.post()
                .uri("/api/generate")
                .body(request)
                .retrieve()
                .body(Map.class);

        return String.valueOf(response.get("response"));
    }

    private String generateWithGemini(String prompt) {

        Map<String, Object> request = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                )
        );

        Map<?, ?> response = restClient.post()
                .uri("/v1beta/models/gemini-2.5-flash:generateContent")
                .body(request)
                .retrieve()
                .body(Map.class);

        List<?> candidates = (List<?>) response.get("candidates");
        Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
        Map<?, ?> content = (Map<?, ?>) candidate.get("content");
        List<?> parts = (List<?>) content.get("parts");
        Map<?, ?> firstPart = (Map<?, ?>) parts.get(0);

        return String.valueOf(firstPart.get("text"));
    }

    public String testOllama() {

        return generateResponse(
                "Explain what a breaking API change is in simple words."
        );
    }
}
