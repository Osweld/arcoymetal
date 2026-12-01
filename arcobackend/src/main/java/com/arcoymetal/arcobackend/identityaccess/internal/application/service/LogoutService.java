package com.arcoymetal.arcobackend.identityaccess.internal.application.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.LogoutUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.TokenService;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.UserRepository;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.InvalidRefreshTokenException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutUseCase {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final SecurityAuditLogger securityAuditLogger;

    @Override
    @Transactional
    public void logout(UUID authenticatedUserId, String refreshToken) {
        if (authenticatedUserId != null) {
            userRepository.findOptionalById(authenticatedUserId).ifPresent(user -> {
                user.revokeSessions();
                userRepository.save(user);
                securityAuditLogger.logInfo("LOGOUT", authenticatedUserId, authenticatedUserId, "Session revoked via access token");
            });
            return;
        }

        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }

        TokenService.RefreshTokenClaims claims;
        try {
            claims = tokenService.parseAndValidateRefreshToken(refreshToken);
        } catch (InvalidRefreshTokenException ignored) {
            return;
        }

        userRepository.findOptionalById(claims.userId()).ifPresent(user -> {
            if (claims.tokenVersion() == user.getTokenVersion()) {
                user.revokeSessions();
                userRepository.save(user);
                securityAuditLogger.logInfo("LOGOUT", claims.userId(), claims.userId(), "Session revoked via refresh cookie");
            }
        });
    }
}
