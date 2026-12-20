package com.evcharging.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.ConnectException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class AIServiceImpl implements AIService {

    private final AIConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AIServiceImpl(AIConfig config) {
        this(config, HttpClient.newBuilder().connectTimeout(config.timeout()).build(), new ObjectMapper());
    }

    AIServiceImpl(AIConfig config, HttpClient httpClient, ObjectMapper objectMapper) {
        this.config = config;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public AIResponse generateResponse(AIRequest request) throws AIServiceException {
        if (!config.hasApiKey()) {
            throw new AIServiceException(
                    "AI assistant is not configured. Set the EV_AI_API_KEY environment variable and restart.");
        }
        if (request == null || request.messages().isEmpty()) {
            throw new AIServiceException("Please enter a question for the AI assistant.");
        }

        String requestBody = serializeRequest(request);
        HttpRequest httpRequest = HttpRequest.newBuilder(config.endpoint())
                .timeout(config.timeout())
                .header("Authorization", "Bearer " + config.apiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (java.net.http.HttpTimeoutException e) {
            throw new AIServiceException("The AI service timed out. Please try again.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AIServiceException("The AI request was interrupted.", e);
        } catch (ConnectException e) {
            throw new AIServiceException("The AI service is unavailable. Check your network and try again.", e);
        } catch (IOException e) {
            throw new AIServiceException("Could not reach the AI service. Check your network and try again.", e);
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw providerError(response.statusCode());
        }

        return parseResponse(response.body());
    }

    private String serializeRequest(AIRequest request) throws AIServiceException {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("model", config.model());
        ArrayNode messages = payload.putArray("messages");
        for (AIRequest.Message message : request.messages()) {
            ObjectNode item = messages.addObject();
            item.put("role", message.role());
            item.put("content", message.content());
        }
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new AIServiceException("Could not prepare the AI request.", e);
        }
    }

    private AIResponse parseResponse(String responseBody) throws AIServiceException {
        try {
            JsonNode content = objectMapper.readTree(responseBody)
                    .path("choices").path(0).path("message").path("content");
            if (!content.isTextual() || content.asText().isBlank()) {
                throw new AIServiceException("The AI service returned an empty or unexpected response.");
            }
            return new AIResponse(content.asText());
        } catch (JsonProcessingException e) {
            throw new AIServiceException("The AI service returned an unreadable response.", e);
        }
    }

    private AIServiceException providerError(int statusCode) {
        if (statusCode == 401 || statusCode == 403) {
            return new AIServiceException("The AI service rejected the configured API key (HTTP "
                    + statusCode + "). Check EV_AI_API_KEY.");
        }
        if (statusCode == 429) {
            return new AIServiceException("The AI service is rate limited (HTTP 429). Please try again later.");
        }
        return new AIServiceException("The AI service returned an error (HTTP " + statusCode + ").");
    }
}
