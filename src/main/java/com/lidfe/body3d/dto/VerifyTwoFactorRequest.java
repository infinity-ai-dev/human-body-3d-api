package com.lidfe.body3d.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para verificação de código 2FA
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyTwoFactorRequest {
    
    @NotBlank(message = "Código 2FA é obrigatório")
    @Pattern(regexp = "\\d{6}", message = "Código 2FA deve ter 6 dígitos")
    private String code;
    
    @NotBlank(message = "User ID é obrigatório")
    private String userId;
}

