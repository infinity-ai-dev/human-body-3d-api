package com.lidfe.body3d.controller;

import com.lidfe.body3d.dto.TwoFactorAuthResponse;
import com.lidfe.body3d.dto.VerifyTwoFactorRequest;
import com.lidfe.body3d.service.TwoFactorAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST para gerenciamento de autenticação de dois fatores (2FA)
 */
@RestController
@RequestMapping("/auth/2fa")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Autenticação 2FA", description = "Endpoints para gerenciamento de autenticação de dois fatores")
public class TwoFactorAuthController {

    private final TwoFactorAuthService twoFactorAuthService;

    /**
     * Gera um novo QR Code para configuração inicial do 2FA
     */
    @PostMapping("/generate")
    @Operation(summary = "Gerar QR Code para 2FA", 
               description = "Gera um novo secret e QR Code para configuração do 2FA")
    public ResponseEntity<TwoFactorAuthResponse> generateTwoFactorAuth(
        @Parameter(description = "ID do usuário")
        @RequestParam String userId,
        
        @Parameter(description = "Email do usuário (para exibição no QR Code)")
        @RequestParam String userEmail
    ) {
        try {
            TwoFactorAuthResponse response = twoFactorAuthService.generateTwoFactorAuth(userId, userEmail);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erro ao gerar 2FA", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Verifica se o código TOTP fornecido é válido
     */
    @PostMapping("/verify")
    @Operation(summary = "Verificar código 2FA", 
               description = "Verifica se o código TOTP fornecido é válido")
    public ResponseEntity<Boolean> verifyCode(
        @Valid @RequestBody VerifyTwoFactorRequest request
    ) {
        try {
            boolean isValid = twoFactorAuthService.verifyCode(request.getUserId(), request.getCode());
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            log.error("Erro ao verificar código 2FA", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    /**
     * Habilita o 2FA após verificação inicial bem-sucedida
     */
    @PostMapping("/enable")
    @Operation(summary = "Habilitar 2FA", 
               description = "Habilita o 2FA após verificação inicial do código")
    public ResponseEntity<TwoFactorAuthResponse> enableTwoFactorAuth(
        @Parameter(description = "ID do usuário")
        @RequestParam String userId,
        
        @Parameter(description = "Código de verificação TOTP")
        @RequestParam String verificationCode
    ) {
        try {
            TwoFactorAuthResponse response = twoFactorAuthService.enableTwoFactorAuth(userId, verificationCode);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erro ao habilitar 2FA", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(TwoFactorAuthResponse.builder()
                    .message("Erro: " + e.getMessage())
                    .enabled(false)
                    .build());
        }
    }

    /**
     * Desabilita o 2FA para um usuário
     */
    @PostMapping("/disable")
    @Operation(summary = "Desabilitar 2FA", 
               description = "Desabilita o 2FA para um usuário")
    public ResponseEntity<TwoFactorAuthResponse> disableTwoFactorAuth(
        @Parameter(description = "ID do usuário")
        @RequestParam String userId
    ) {
        try {
            TwoFactorAuthResponse response = twoFactorAuthService.disableTwoFactorAuth(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erro ao desabilitar 2FA", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(TwoFactorAuthResponse.builder()
                    .message("Erro: " + e.getMessage())
                    .enabled(true)
                    .build());
        }
    }

    /**
     * Verifica se o usuário tem 2FA habilitado
     */
    @GetMapping("/status")
    @Operation(summary = "Verificar status do 2FA", 
               description = "Retorna se o usuário tem 2FA habilitado")
    public ResponseEntity<Boolean> getTwoFactorAuthStatus(
        @Parameter(description = "ID do usuário")
        @RequestParam String userId
    ) {
        try {
            boolean enabled = twoFactorAuthService.isTwoFactorAuthEnabled(userId);
            return ResponseEntity.ok(enabled);
        } catch (Exception e) {
            log.error("Erro ao verificar status do 2FA", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }
}

