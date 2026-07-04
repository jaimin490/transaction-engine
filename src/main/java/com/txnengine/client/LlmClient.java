package com.txnengine.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.txnengine.client.dto.GeminiCandidate;
import com.txnengine.client.dto.GeminiContent;
import com.txnengine.client.dto.GeminiGenerationConfig;
import com.txnengine.client.dto.GeminiPart;
import com.txnengine.client.dto.GeminiRequest;
import com.txnengine.client.dto.GeminiResponse;
import com.txnengine.client.dto.LlmResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class LlmClient {

    private final ObjectMapper objectMapper;
    private final RestClient geminiRestClient;

    @Value("${categorization.llm.api-key}")
    private String apiKey;

    @Value("${categorization.llm.model}")
    private String model;

    public Optional<LlmResponse> categorizeMerchant(String merchantName) {
        try {
            String prompt = String.format(
                "Categorise the financial transaction merchant name \"%s\" into a category and sub-category. " +
                "Respond ONLY with a JSON object in this format: " +
                "{\"category\": \"string\", \"subCategory\": \"string\", \"confidence\": 0.0}. " +
                "Ensure confidence is a number between 0.00 and 1.00.",
                merchantName
            );

            var request = new GeminiRequest(
                    List.of(new GeminiContent(List.of(new GeminiPart(prompt)))),
                new GeminiGenerationConfig("application/json")
            );

            var responseBody = geminiRestClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/{model}:generateContent")
                            .queryParam("key", apiKey)
                            .build(model))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(String.class);

            var geminiResponse = objectMapper.readValue(responseBody, GeminiResponse.class);
            if (geminiResponse == null || geminiResponse.getCandidates() == null || geminiResponse.getCandidates().isEmpty()) {
                log.warn("Gemini response is empty or null for merchant: {}", merchantName);
                return Optional.empty();
            }

            var candidate = geminiResponse.getCandidates().get(0);
            if (candidate.getContent() == null || candidate.getContent().getParts() == null || candidate.getContent().getParts().isEmpty()) {
                log.warn("No parts found in Gemini response candidate for merchant: {}", merchantName);
                return Optional.empty();
            }

            var jsonText = candidate.getContent().getParts().get(0).getText();
            var llmResponse = objectMapper.readValue(jsonText, LlmResponse.class);
            return Optional.of(llmResponse);

        } catch (Exception e) {
            log.error("Failed to categorize merchant '{}' via Gemini API", merchantName, e);
            return Optional.empty();
        }
    }
}
