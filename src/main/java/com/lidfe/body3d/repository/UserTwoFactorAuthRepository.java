package com.lidfe.body3d.repository;

import com.lidfe.body3d.model.UserTwoFactorAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositório para operações de banco de dados relacionadas a 2FA
 */
@Repository
public interface UserTwoFactorAuthRepository extends JpaRepository<UserTwoFactorAuth, Long> {
    
    /**
     * Busca configuração de 2FA por userId
     */
    Optional<UserTwoFactorAuth> findByUserId(String userId);
    
    /**
     * Verifica se usuário tem 2FA habilitado
     */
    boolean existsByUserIdAndEnabledTrue(String userId);
}

