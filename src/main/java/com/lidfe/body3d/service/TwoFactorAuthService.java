package com.lidfe.body3d.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lidfe.body3d.dto.TwoFactorAuthResponse;
import com.lidfe.body3d.model.UserTwoFactorAuth;
import com.lidfe.body3d.repository.UserTwoFactorAuthRepository;
import dev.samstevens.totp.code.*;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Optional;

/**
 * Serviço para gerenciamento de autenticação de dois fatores (2FA)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TwoFactorAuthService {

    private final UserTwoFactorAuthRepository repository;
    
    @Value("${app.name:LIDFE}")
    private String appName;

    private static final SecretGenerator secretGenerator = new DefaultSecretGenerator();
    private static final QrGenerator qrGenerator = new dev.samstevens.totp.qr.ZxingPngQrGenerator();
    private static final CodeGenerator codeGenerator = new DefaultCodeGenerator();
    private static final TimeProvider timeProvider = new SystemTimeProvider();
    private static final CodeVerifier verifier = new DefaultCodeVerifier(codeGenerator, timeProvider);

    /**
     * Gera um novo secret e QR code para configuração inicial do 2FA
     */
    @Transactional
    public TwoFactorAuthResponse generateTwoFactorAuth(String userId, String userEmail) {
        try {
            // Gera um novo secret
            String secret = secretGenerator.generate();
            
            // Cria ou atualiza o registro
            UserTwoFactorAuth twoFactorAuth = repository.findByUserId(userId)
                .orElse(UserTwoFactorAuth.builder()
                    .userId(userId)
                    .enabled(false)
                    .build());
            
            twoFactorAuth.setSecret(secret);
            twoFactorAuth.setEnabled(false); // Ainda não habilitado até verificar
            
            repository.save(twoFactorAuth);
            
            // Gera QR Code
            String qrCodeUrl = generateQrCodeUrl(userId, userEmail, secret);
            String qrCodeBase64 = generateQrCodeBase64(qrCodeUrl);
            
            return TwoFactorAuthResponse.builder()
                .qrCodeUrl(qrCodeBase64)
                .secret(secret)
                .enabled(false)
                .message("QR Code gerado com sucesso. Escaneie com seu aplicativo autenticador.")
                .build();
                
        } catch (Exception e) {
            log.error("Erro ao gerar 2FA para usuário: {}", userId, e);
            throw new RuntimeException("Erro ao gerar configuração 2FA: " + e.getMessage());
        }
    }

    /**
     * Verifica se o código TOTP fornecido é válido
     */
    @Transactional
    public boolean verifyCode(String userId, String code) {
        try {
            Optional<UserTwoFactorAuth> twoFactorAuthOpt = repository.findByUserId(userId);
            
            if (twoFactorAuthOpt.isEmpty()) {
                log.warn("Tentativa de verificação 2FA para usuário sem configuração: {}", userId);
                return false;
            }
            
            UserTwoFactorAuth twoFactorAuth = twoFactorAuthOpt.get();
            String secret = twoFactorAuth.getSecret();
            
            // Verifica o código
            boolean isValid = verifier.isValidCode(secret, code);
            
            if (isValid) {
                // Atualiza timestamp da última verificação
                twoFactorAuth.setLastVerifiedAt(java.time.LocalDateTime.now());
                repository.save(twoFactorAuth);
                log.info("Código 2FA verificado com sucesso para usuário: {}", userId);
            } else {
                log.warn("Código 2FA inválido para usuário: {}", userId);
            }
            
            return isValid;
            
        } catch (Exception e) {
            log.error("Erro ao verificar código 2FA para usuário: {}", userId, e);
            return false;
        }
    }

    /**
     * Habilita o 2FA após verificação inicial bem-sucedida
     */
    @Transactional
    public TwoFactorAuthResponse enableTwoFactorAuth(String userId, String verificationCode) {
        try {
            Optional<UserTwoFactorAuth> twoFactorAuthOpt = repository.findByUserId(userId);
            
            if (twoFactorAuthOpt.isEmpty()) {
                throw new RuntimeException("Configuração 2FA não encontrada. Gere um novo QR code primeiro.");
            }
            
            UserTwoFactorAuth twoFactorAuth = twoFactorAuthOpt.get();
            
            // Verifica o código antes de habilitar
            if (!verifyCode(userId, verificationCode)) {
                throw new RuntimeException("Código de verificação inválido. Não foi possível habilitar 2FA.");
            }
            
            twoFactorAuth.setEnabled(true);
            repository.save(twoFactorAuth);
            
            log.info("2FA habilitado com sucesso para usuário: {}", userId);
            
            return TwoFactorAuthResponse.builder()
                .enabled(true)
                .message("2FA habilitado com sucesso!")
                .build();
                
        } catch (Exception e) {
            log.error("Erro ao habilitar 2FA para usuário: {}", userId, e);
            throw new RuntimeException("Erro ao habilitar 2FA: " + e.getMessage());
        }
    }

    /**
     * Desabilita o 2FA para um usuário
     */
    @Transactional
    public TwoFactorAuthResponse disableTwoFactorAuth(String userId) {
        try {
            Optional<UserTwoFactorAuth> twoFactorAuthOpt = repository.findByUserId(userId);
            
            if (twoFactorAuthOpt.isEmpty()) {
                throw new RuntimeException("Configuração 2FA não encontrada.");
            }
            
            UserTwoFactorAuth twoFactorAuth = twoFactorAuthOpt.get();
            twoFactorAuth.setEnabled(false);
            repository.save(twoFactorAuth);
            
            log.info("2FA desabilitado para usuário: {}", userId);
            
            return TwoFactorAuthResponse.builder()
                .enabled(false)
                .message("2FA desabilitado com sucesso!")
                .build();
                
        } catch (Exception e) {
            log.error("Erro ao desabilitar 2FA para usuário: {}", userId, e);
            throw new RuntimeException("Erro ao desabilitar 2FA: " + e.getMessage());
        }
    }

    /**
     * Verifica se o usuário tem 2FA habilitado
     */
    public boolean isTwoFactorAuthEnabled(String userId) {
        return repository.existsByUserIdAndEnabledTrue(userId);
    }

    /**
     * Gera a URL do QR Code no formato otpauth://
     */
    private String generateQrCodeUrl(String userId, String userEmail, String secret) {
        // Formato: otpauth://totp/Issuer:Label?secret=SECRET&issuer=Issuer&algorithm=SHA1&digits=6&period=30
        String label = userEmail.replace(" ", "%20");
        String issuer = appName.replace(" ", "%20");
        return String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s&algorithm=SHA1&digits=6&period=30",
            issuer, label, secret, issuer);
    }

    /**
     * Gera QR Code em base64 para exibição no frontend
     */
    private String generateQrCodeBase64(String qrCodeUrl) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrCodeUrl, BarcodeFormat.QR_CODE, 300, 300);
            
            BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(qrImage, "PNG", baos);
            byte[] imageBytes = baos.toByteArray();
            
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
            
        } catch (WriterException | IOException e) {
            log.error("Erro ao gerar QR Code em base64", e);
            throw new RuntimeException("Erro ao gerar QR Code: " + e.getMessage());
        }
    }
}

