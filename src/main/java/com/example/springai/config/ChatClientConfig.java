package com.example.springai.config;

import static com.example.springai.provider.AiProviderRegistry.GROK;
import static com.example.springai.provider.AiProviderRegistry.OPENAI;

import com.example.springai.provider.AiProviderRegistry;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class ChatClientConfig {

    /** Builds a ChatClient for every configured model of every provider and registers them in the registry. */
    @Bean
    AiProviderRegistry aiProviderRegistry(GrokProperties grokProperties, OpenAiChatModel openAiChatModel) {
        Map<String, List<ChatClient>> providerChatClients = Map.of(
                GROK, grokProperties.models().stream()
                        .map(model -> createGrokChatClient(grokProperties, model))
                        .toList(),
                OPENAI, List.of(ChatClient.create(openAiChatModel)));
        return new AiProviderRegistry(grokProperties, openAiChatModel, providerChatClients);
    }

    /** Grok exposes an OpenAI-compatible API, so the OpenAI chat model is pointed at the Grok base URL. */
    private ChatClient createGrokChatClient(GrokProperties properties, String model) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .baseUrl(properties.baseUrl())
                .apiKey(properties.apiKey())
                .model(model)
                .temperature(properties.temperature())
                .build();
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .options(options)
                .build();
        return ChatClient.create(chatModel);
    }
}
