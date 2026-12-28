package com.example.springai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "spring.ai.grok")
public record GrokProperties(String baseUrl, String apiKey, List<String> models, Double temperature) {
}
