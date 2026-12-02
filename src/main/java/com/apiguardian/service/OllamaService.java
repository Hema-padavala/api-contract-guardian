
package com.apiguardian.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OllamaService {

    private final RestClient restClient;
    private final boolean useGemini;

    public OllamaService(RestClient.Builder builder) {

        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey != null && !apiKey.isBlank()) {

            this.useGemini = true;

            this.restClient = builder
                    .baseUrl("https://generativelanguage.googleapis.com")
                    .defaultHeader("x-goog-api-key", apiKey.trim())
                    .build();

        } else {

            this.useGemini = false;

            this.restClient = builder
                    .baseUrl("http://localhost:11434")
                    .build();
        }
    }

    public String generateResponse(String prompt) {

        if (useGemini) {
            return generateWithGemini(prompt);
        }

        return generateWithOllama(prompt);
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
