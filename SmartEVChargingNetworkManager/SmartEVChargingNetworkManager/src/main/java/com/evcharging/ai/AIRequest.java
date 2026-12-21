package com.evcharging.ai;

import java.util.List;
import java.util.Objects;

public record AIRequest(List<Message> messages) {

    public AIRequest {
        messages = List.copyOf(messages);
    }

    public record Message(String role, String content) {
        public Message {
            Objects.requireNonNull(role, "role");
            Objects.requireNonNull(content, "content");
        }
    }
}
