package com.example.springai.service;

import static com.example.springai.mapper.UserSupportResponseMapper.toUserSupportResponse;

import com.example.springai.dto.UserSupportRequest;
import com.example.springai.dto.UserSupportResponse;
import com.example.springai.exception.AllProvidersFailedException;
import com.example.springai.provider.LlmProviderChain;
import com.example.springai.provider.AiChatClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.PromptSystemSpec;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

@Slf4j
@Service
public class ChatService {

    private final LlmProviderChain llmProviderChain;
    private final Resource supportSystemPrompt;

    public ChatService(LlmProviderChain llmProviderChain,
                       @Value("classpath:prompt/support-system.st") Resource supportSystemPrompt) {
        this.llmProviderChain = llmProviderChain;
        this.supportSystemPrompt = supportSystemPrompt;
    }

    public UserSupportResponse chat(String provider, UserSupportRequest request) {
        log.debug("Calling {} provider with complaint: {}", provider, request.getComplaint());
        ChatResponse chatResponse = llmProviderChain.resolve(provider).stream()
                .map(aiChatClient -> tryCallAiModel(aiChatClient, request))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(() -> new AllProvidersFailedException(provider));
        return toUserSupportResponse(chatResponse);
    }

    public Flux<String> chatStream(String provider, UserSupportRequest request) {
        log.debug("Streaming from {} provider with complaint: {}", provider, request.getComplaint());
        List<AiChatClient> aiChatClients = llmProviderChain.resolve(provider);
        return streamWithFallback(aiChatClients, provider, request);
    }

    /** Falls back to the next client only if the current one fails before sending any chunk. */
    private Flux<String> streamWithFallback(List<AiChatClient> aiChatClients, String provider, UserSupportRequest request) {
        if (aiChatClients.isEmpty()) {
            return Flux.error(new AllProvidersFailedException(provider));
        }
        AiChatClient aiChatClient = aiChatClients.getFirst();
        List<AiChatClient> fallbackClients = aiChatClients.subList(1, aiChatClients.size());
        return Flux.defer(() -> {
            AtomicBoolean chunkSent = new AtomicBoolean(false);
            return callStreamingAiModel(aiChatClient.chatClient(), request)
                    .doOnNext(chunk -> chunkSent.set(true))
                    .doOnComplete(() -> log.info("{} stream completed", aiChatClient.name()))
                    .onErrorResume(e -> {
                        if (chunkSent.get()) {
                            log.error("{} stream failed midway, not falling back", aiChatClient.name(), e);
                            return Flux.error(e);
                        }
                        log.warn("{} stream failed, trying next in fallback chain", aiChatClient.name(), e);
                        return streamWithFallback(fallbackClients, provider, request);
                    });
        });
    }

    private Optional<ChatResponse> tryCallAiModel(AiChatClient aiChatClient, UserSupportRequest request) {
        try {
            // TODO: temporary, for testing fallback to the second Grok model. Remove after testing.
            // if ("Grok-Primary-Model".equals(aiChatClient.name())) {
            //     throw new IllegalStateException("Simulated failure for Grok-Primary-Model");
            // }
            ChatResponse chatResponse = callAiModel(aiChatClient.chatClient(), request);
            log.info("{} call succeeded", aiChatClient.name());
            return Optional.of(chatResponse);
        } catch (RuntimeException e) {
            log.warn("{} call failed, trying next in fallback chain", aiChatClient.name(), e);
            return Optional.empty();
        }
    }

    private ChatResponse callAiModel(ChatClient chatClient, UserSupportRequest request) {
        return chatClient.prompt()
                .system(buildSystemPrompt(request))
                .user(request.getComplaint())
                .call()
                .chatResponse();
    }

    private Flux<String> callStreamingAiModel(ChatClient chatClient, UserSupportRequest request) {
        return chatClient.prompt()
                .system(buildSystemPrompt(request))
                .user(request.getComplaint())
                .stream()
                .content();
    }

    private Consumer<PromptSystemSpec> buildSystemPrompt(UserSupportRequest request) {
        return system -> system.text(supportSystemPrompt).params(populateSystemPromptPlaceHolders(request));
    }

    private Map<String, Object> populateSystemPromptPlaceHolders(UserSupportRequest request) {
        return Map.of("customerName", request.getCustomerName(), "tone", request.getTone());
    }
}
