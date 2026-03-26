package com.lidfe.body3d.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade para armazenar informações de autenticação de dois fatores (2FA)
 */
@Entity
@Table(name = "user_two_factor_auth", uniqueConstraints = {
    @UniqueConstraint(columnNames = "userId")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTwoFactorAuth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ID do usuário (do Supabase)
     */
    @Column(nullable = false, unique = true)
    private String userId;

    /**
     * Secret compartilhado para gerar códigos TOTP
     */
    @Column(nullable = false, length = 500)
    private String secret;

    /**
     * Se o 2FA está habilitado para este usuário
     */
    @Column(nullable = false)
    private Boolean enabled = false;

    /**
     * Timestamp de quando foi criado
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp da última atualização
     */
    private LocalDateTime updatedAt;

    /**
     * Timestamp da última verificação bem-sucedida
     */
    private LocalDateTime lastVerifiedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

