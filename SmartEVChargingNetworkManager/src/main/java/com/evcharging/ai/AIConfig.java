package com.evcharging.ai;

import java.net.URI;
import java.time.Duration;

public record AIConfig(URI endpoint, String apiKey, String model, Duration timeout) {

    private static final String DEFAULT_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";
    private static final String DEFAULT_MODEL = "gemini-3.5-flash-lite";
    private static final long DEFAULT_TIMEOUT_SECONDS = 30;
   

    public AIConfig {
        if (endpoint == null || !endpoint.isAbsolute()
                || endpoint.getHost() == null
                || !("http".equalsIgnoreCase(endpoint.getScheme())
                || "https".equalsIgnoreCase(endpoint.getScheme()))) {
            throw new IllegalArgumentException("AI endpoint must be an absolute HTTP or HTTPS URL");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("AI model cannot be empty");
        }
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("AI timeout must be greater than zero");
        }
        apiKey = apiKey == null || apiKey.isBlank() ? null : apiKey.trim();
        model = model.trim();
    }

    public static AIConfig fromEnvironment() throws AIServiceException {
        String endpointValue = environmentOrDefault("EV_AI_API_URL", DEFAULT_ENDPOINT);
        String model = environmentOrDefault("EV_AI_MODEL", DEFAULT_MODEL);
        String key = System.getenv("EV_AI_API_KEY");
        String timeoutValue = environmentOrDefault(
                "EV_AI_TIMEOUT_SECONDS", Long.toString(DEFAULT_TIMEOUT_SECONDS));

        try {
            URI endpoint = URI.create(endpointValue);
            long timeoutSeconds = Long.parseLong(timeoutValue);
            return new AIConfig(endpoint, key, model, Duration.ofSeconds(timeoutSeconds));
        } catch (IllegalArgumentException e) {
            throw new AIServiceException(
                    "Invalid AI configuration. Check EV_AI_API_URL, EV_AI_MODEL, and EV_AI_TIMEOUT_SECONDS.", e);
        }
    }

    public boolean hasApiKey() {
        return apiKey != null;
    }

    @Override
    public String toString() {
        return "AIConfig[endpoint=<configured>, apiKey=<redacted>, model=" + model
                + ", timeout=" + timeout + "]";
    }

    private static String environmentOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
