package com.example.springai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSupportResponse {

    private String reply;
    private String model;
    private Integer inputTokens;
    private Integer outputTokens;
    private String finishReason;
}
