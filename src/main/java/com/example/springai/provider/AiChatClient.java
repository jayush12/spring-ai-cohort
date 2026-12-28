package com.example.springai.provider;

import org.springframework.ai.chat.client.ChatClient;

public record AiChatClient(String name, ChatClient chatClient) {
}
