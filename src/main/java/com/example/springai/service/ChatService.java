package com.example.springai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient grokChatClient;
    private final ChatClient openAiChatClient;

    public ChatService(@Qualifier("grokChatClient") ChatClient grokChatClient,
                       @Qualifier("openAiChatClient") ChatClient openAiChatClient) {
        this.grokChatClient = grokChatClient;
        this.openAiChatClient = openAiChatClient;
    }

    public String chat(String message) {
        return grokChatClient.prompt().user(message).call().content();
    }
}
