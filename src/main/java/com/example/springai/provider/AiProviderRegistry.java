package com.example.springai.provider;

import static java.util.Objects.requireNonNullElse;
import static org.springframework.ai.openai.OpenAiChatOptions.DEFAULT_CHAT_MODEL;

import com.example.springai.config.GrokProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Read-only registry of the AI providers configured in the application and their models, built at startup. */
public class AiProviderRegistry {

    public static final String GROK = "grok";
    public static final String OPENAI = "openai";

    private final Map<String, List<String>> providerAndModels;
    private final Map<String, List<ChatClient>> providerChatClients;

    public AiProviderRegistry(GrokProperties grokProperties, OpenAiChatModel openAiChatModel,
                              Map<String, List<ChatClient>> providerChatClients) {
        this.providerAndModels = Map.of(
            GROK, List.copyOf(grokProperties.models()),
            OPENAI, List.of(resolveOpenAiModel(openAiChatModel))
        );
        this.providerChatClients = Map.copyOf(providerChatClients);
    }

    public Set<String> getProviders() {
        return providerAndModels.keySet();
    }

    /** Returns the models of the given provider, or an empty list if the provider is not configured. */
    public List<String> getModels(String provider) {
        return providerAndModels.getOrDefault(provider, List.of());
    }

    public Map<String, List<String>> getProviderAndModels() {
        return providerAndModels;
    }

    /** Returns the client for the provider's model at the given position in its models list. */
    public ChatClient getChatClient(String provider, int modelIndex) {
        return providerChatClients.get(provider).get(modelIndex);
    }

    private static String resolveOpenAiModel(OpenAiChatModel openAiChatModel) {
        return requireNonNullElse(openAiChatModel.getOptions().getModel(), DEFAULT_CHAT_MODEL);
    }
}
