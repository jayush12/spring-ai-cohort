package com.example.springai.mapper;

import com.example.springai.dto.UserSupportResponse;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;

public final class UserSupportResponseMapper {

    private UserSupportResponseMapper() {
    }

    public static UserSupportResponse toUserSupportResponse(ChatResponse chatResponse) {
        Generation generation = chatResponse.getResult();
        Usage usage = chatResponse.getMetadata().getUsage();
        return UserSupportResponse.builder()
                .reply(generation.getOutput().getText())
                .model(chatResponse.getMetadata().getModel())
                .inputTokens(usage.getPromptTokens())
                .outputTokens(usage.getCompletionTokens())
                .finishReason(generation.getMetadata().getFinishReason())
                .build();
    }
}
