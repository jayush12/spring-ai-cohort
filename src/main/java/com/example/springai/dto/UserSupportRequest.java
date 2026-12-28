package com.example.springai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSupportRequest {

    @NotBlank
    private String customerName;
    @NotBlank
    private String complaint;
    @NotBlank
    private String tone;
}
