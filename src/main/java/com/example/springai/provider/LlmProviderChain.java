package com.example.springai.provider;

import static com.example.springai.provider.AiProviderRegistry.GROK;
import static com.example.springai.provider.AiProviderRegistry.OPENAI;

import com.example.springai.exception.InvalidProviderException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LlmProviderChain {

    private final AiChatClient grokPrimary;
    private final AiChatClient grokSecondary;
    private final AiChatClient openAi;

    public LlmProviderChain(AiProviderRegistry registry) {
        this.grokPrimary = new AiChatClient("Grok-Primary-Model", registry.getChatClient(GROK, 0));
        this.grokSecondary = new AiChatClient("Grok-Secondary-Model", registry.getChatClient(GROK, 1));
        this.openAi = new AiChatClient("OpenAI-Model", registry.getChatClient(OPENAI, 0));
    }

    /** Returns the ordered fallback chain of clients for the given provider. */
    public List<AiChatClient> resolve(String provider) {
        return switch (provider) {
            case "primary" -> List.of(grokPrimary, grokSecondary, openAi);
            case "secondary" -> List.of(grokSecondary, openAi);
            default -> throw new InvalidProviderException(provider);
        };
    }
}
