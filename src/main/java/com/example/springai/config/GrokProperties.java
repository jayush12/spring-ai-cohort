package com.example.springai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.ai.grok")
public record GrokProperties(String baseUrl, String apiKey, String model) {
}
