package com.evcharging.ai;

import com.evcharging.main.ConsoleInput;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AIServiceImplTest {

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void sendsConfiguredModelAndConversationAndParsesResponse() throws Exception {
        AtomicReference<String> requestBody = new AtomicReference<>();
        AtomicReference<String> authorization = new AtomicReference<>();
        startServer(exchange -> {
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            respond(exchange, 200, """
                    {"choices":[{"message":{"content":"AC charging uses an onboard charger."}}]}
                    """);
        });

        AIService service = new AIServiceImpl(config("test-key", Duration.ofSeconds(2)));
        AIResponse response = service.generateResponse(new AIRequest(List.of(
                new AIRequest.Message("system", "Answer EV questions."),
                new AIRequest.Message("user", "What is AC charging?"))));

        JsonNode payload = new ObjectMapper().readTree(requestBody.get());
        assertEquals("test-model", payload.path("model").asText());
        assertEquals(2, payload.path("messages").size());
        assertEquals("user", payload.path("messages").get(1).path("role").asText());
        assertEquals("What is AC charging?", payload.path("messages").get(1).path("content").asText());
        assertEquals("Bearer test-key", authorization.get());
        assertEquals("AC charging uses an onboard charger.", response.content());
    }

    @Test
    void missingApiKeyFailsWithoutSendingARequest() throws Exception {
        AtomicBoolean requestReceived = new AtomicBoolean();
        startServer(exchange -> {
            requestReceived.set(true);
            respond(exchange, 200, "{\"choices\":[{\"message\":{\"content\":\"unexpected\"}}]}");
        });
        AIService service = new AIServiceImpl(config(null, Duration.ofSeconds(2)));
        AIRequest request = new AIRequest(List.of(new AIRequest.Message("user", "What is an EV?")));

        AIServiceException error = assertThrows(AIServiceException.class,
                () -> service.generateResponse(request));

        assertTrue(error.getMessage().contains("EV_AI_API_KEY"));
        assertFalse(requestReceived.get());
    }

    @Test
    void configurationStringRedactsApiKey() {
        AIConfig config = new AIConfig(URI.create("http://localhost/chat"),
                "private-test-key", "test-model", Duration.ofSeconds(2));

        assertFalse(config.toString().contains("private-test-key"));
    }

    @Test
    void reportsProviderHttpErrorsWithoutExposingResponseBody() throws Exception {
        startServer(exchange -> respond(exchange, 429, "{\"error\":{\"message\":\"private provider detail\"}}"));
        AIService service = new AIServiceImpl(config("test-key", Duration.ofSeconds(2)));

        AIServiceException error = assertThrows(AIServiceException.class,
                () -> service.generateResponse(new AIRequest(List.of(
                        new AIRequest.Message("user", "What is a charging connector?")))));

        assertTrue(error.getMessage().contains("HTTP 429"));
        assertFalse(error.getMessage().contains("private provider detail"));
    }

    @Test
    void reportsRequestTimeout() throws Exception {
        startServer(exchange -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
        AIService service = new AIServiceImpl(config("test-key", Duration.ofMillis(100)));

        AIServiceException error = assertThrows(AIServiceException.class,
                () -> service.generateResponse(new AIRequest(List.of(
                        new AIRequest.Message("user", "How fast is DC charging?")))));

        assertTrue(error.getMessage().contains("timed out"));
    }

    @Test
    void chatbotKeepsContextUntilConversationIsCleared() {
        List<AIRequest> requests = new ArrayList<>();
        AIService service = request -> {
            requests.add(request);
            return new AIResponse("A helpful EV answer.");
        };
        String input = "1\nWhat is AC charging?\n2\nHow fast is DC charging?\n3\n4\n"
                + "1\nWhat is an EV connector?\n5\n";
        EVChatbot chatbot = new EVChatbot(service, new ConsoleInput(new Scanner(input)));

        chatbot.run();

        assertEquals(List.of(2, 4, 6, 2), requests.stream().map(r -> r.messages().size()).toList());
        assertEquals("system", requests.get(0).messages().get(0).role());
        assertEquals("How fast is DC charging?", requests.get(1).messages().get(3).content());
        assertTrue(requests.get(2).messages().get(5).content().startsWith("Explain how"));
        assertEquals("What is an EV connector?", requests.get(3).messages().get(1).content());
    }

    private AIConfig config(String key, Duration timeout) {
        return new AIConfig(URI.create("http://localhost:" + server.getAddress().getPort() + "/chat"),
                key, "test-model", timeout);
    }

    private void startServer(com.sun.net.httpserver.HttpHandler handler) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/chat", handler);
        server.start();
    }

    private static void respond(com.sun.net.httpserver.HttpExchange exchange, int status, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
