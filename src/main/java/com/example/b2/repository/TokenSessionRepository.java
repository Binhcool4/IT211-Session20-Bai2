package com.example.b2.repository;

import com.example.b2.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    Optional<TokenSession> findByRefreshTokenValue(String refreshTokenValue);
    List<TokenSession> findAllByAccount_IdAndIsRevokedFalseAndIsExpiredFalse(Long accountId);
    boolean existsByAccount_UsernameAndIsRevokedFalseAndIsExpiredFalse(String username);
}