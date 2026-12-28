package com.example.springai.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE;

import com.example.springai.dto.UserSupportRequest;
import com.example.springai.dto.UserSupportResponse;
import com.example.springai.service.ChatService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
@RequestMapping("/api/v1/support/reply")
public class SupportReplyController {

    private final ChatService chatService;

    public SupportReplyController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping(produces = APPLICATION_JSON_VALUE)
    public UserSupportResponse chat(@RequestParam String provider, @Valid @RequestBody UserSupportRequest request) {
        log.info("Support reply request received, provider={}, tone={}", provider, request.getTone());
        log.debug("Request payload: {}", request);
        return chatService.chat(provider, request);
    }

    @PostMapping(path = "/stream", produces = TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam String provider, @Valid @RequestBody UserSupportRequest request) {
        log.info("Support reply stream request received, provider={}, tone={}", provider, request.getTone());
        log.debug("Request payload: {}", request);
        return chatService.chatStream(provider, request);
    }
}
