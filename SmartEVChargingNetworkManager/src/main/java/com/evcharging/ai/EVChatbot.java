package com.evcharging.ai;

import com.evcharging.main.ConsoleInput;

import java.util.ArrayList;
import java.util.List;

public class EVChatbot {

    private static final String SYSTEM_PROMPT = """
            You are the EV Smart Assistant for the SmartEVChargingNetworkManager console application.
            Answer EV, battery, connector, charging-speed, charging-cost, and application-usage questions
            clearly and conversationally. Explain uncertainty and avoid claiming that estimates are exact.
            This application manages stations, chargers and connector types; driver and vehicle registration;
            reservations; charging sessions; wallet payments and invoices; and station/revenue/energy reports.
            You have no access to the live application, database, station availability, driver records, or personal
            information. Never claim to look up that information, execute SQL, or provide database credentials.
            Do not ask users to share passwords, API keys, or sensitive personal information.
            """;

    private final AIService aiService;
    private final ConsoleInput input;
    private final List<AIRequest.Message> conversation = new ArrayList<>();

    public EVChatbot(AIService aiService, ConsoleInput input) {
        this.aiService = aiService;
        this.input = input;
        resetConversation();
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n===== EV SMART ASSISTANT =====");
            System.out.println("1. Ask an EV-related question");
            System.out.println("2. Ask about EV charging");
            System.out.println("3. Learn about the charging management system");
            System.out.println("4. Clear conversation");
            System.out.println("5. Exit assistant");

            switch (input.readInt("Choose: ")) {
                case 1 -> ask(input.readText("Your EV question: "));
                case 2 -> ask(input.readText("Your EV charging question: "));
                case 3 -> ask("Explain how the SmartEVChargingNetworkManager works for a new user. "
                        + "Cover its stations and chargers, connector search, reservations, charging sessions, "
                        + "wallet invoices, and reports. Explain that you cannot access live or personal data.");
                case 4 -> {
                    resetConversation();
                    System.out.println("Conversation cleared.");
                }
                case 5 -> running = false;
                default -> System.out.println("Please choose a number from 1 to 5.");
            }
        }
    }

    private void ask(String question) {
        AIRequest.Message userMessage = new AIRequest.Message("user", question);
        conversation.add(userMessage);
        try {
            AIResponse response = aiService.generateResponse(new AIRequest(conversation));
            conversation.add(new AIRequest.Message("assistant", response.content()));
            System.out.println("\nEV Assistant:\n" + response.content());
        } catch (AIServiceException e) {
            conversation.remove(conversation.size() - 1);
            System.out.println("\nEV Assistant is unavailable: " + e.getMessage());
        }
    }

    private void resetConversation() {
        conversation.clear();
        conversation.add(new AIRequest.Message("system", SYSTEM_PROMPT));
    }
}
