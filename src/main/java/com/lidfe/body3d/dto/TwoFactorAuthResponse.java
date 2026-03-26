package com.lidfe.body3d.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para resposta de operações de 2FA
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TwoFactorAuthResponse {
    
    /**
     * URL do QR Code em base64 para configuração
     */
    private String qrCodeUrl;
    
    /**
     * Secret em formato legível para entrada manual
     */
    private String secret;
    
    /**
     * Se o 2FA está habilitado
     */
    private Boolean enabled;
    
    /**
     * Mensagem de sucesso ou erro
     */
    private String message;
}

