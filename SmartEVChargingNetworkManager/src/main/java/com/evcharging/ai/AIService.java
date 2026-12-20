package com.evcharging.ai;

public interface AIService {
    AIResponse generateResponse(AIRequest request) throws AIServiceException;
}
