package com.example.b2.service;

import com.example.b2.entity.Account;
import com.example.b2.entity.TokenSession;
import com.example.b2.repository.AccountRepository;
import com.example.b2.repository.TokenSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;
    private final JwtService jwtService;

    @Transactional
    public Map<String, String> login(String username, String password) {
        Account account = accountRepository.findByUsername(username)
                .filter(acc -> acc.getPassword().equals(password))
                .orElseThrow(() -> new RuntimeException("Sai thong tin dang nhap"));

        String accessToken = jwtService.generateAccessToken(account);
        String refreshToken = jwtService.generateRefreshToken(account);

        revokeAllUserSessions(account.getId());

        tokenSessionRepository.save(TokenSession.builder()
                .account(account)
                .refreshTokenValue(refreshToken)
                .isExpired(false)
                .isRevoked(false)
                .build());

        return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
    }

    @Transactional
    public Map<String, String> refresh(String refreshToken) {
        TokenSession session = tokenSessionRepository.findByRefreshTokenValue(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh Token khong hop le"));

        if (session.isRevoked() || session.isExpired()) {
            throw new RuntimeException("Phien lam viec da bi thu hoi hoac het han");
        }

        String newAccessToken = jwtService.generateAccessToken(session.getAccount());
        return Map.of("accessToken", newAccessToken);
    }

    @Transactional
    public void logout(String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Account khong ton tai"));
        revokeAllUserSessions(account.getId());
    }

    private void revokeAllUserSessions(Long accountId) {
        List<TokenSession> validSessions = tokenSessionRepository.findAllByAccount_IdAndIsRevokedFalseAndIsExpiredFalse(accountId);
        if (validSessions.isEmpty()) return;

        List<TokenSession> updatedSessions = validSessions.stream()
                .peek(session -> {
                    session.setExpired(true);
                    session.setRevoked(true);
                })
                .collect(Collectors.toList());

        tokenSessionRepository.saveAll(updatedSessions);
    }
}