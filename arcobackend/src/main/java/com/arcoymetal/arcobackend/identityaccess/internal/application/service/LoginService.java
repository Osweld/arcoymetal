package com.arcoymetal.arcobackend.identityaccess.internal.application.service;

import java.util.Locale;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.LoginCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.AuthenticatedSession;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.AuthenticatedUserView;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.LoginUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.PasswordHasher;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.TokenService;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.UserRepository;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.User;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.InvalidCredentialsException;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.UserAccountInactiveException;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.UserStatus;

@Service
public class LoginService implements LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenService tokenService;
    private final SecurityAuditLogger securityAuditLogger;
    private final int maxFailedAttempts;

    public LoginService(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenService tokenService,
            SecurityAuditLogger securityAuditLogger,
            @Value("${arco.security.login.max-failed-attempts:5}") int maxFailedAttempts
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenService = tokenService;
        this.securityAuditLogger = securityAuditLogger;
        this.maxFailedAttempts = maxFailedAttempts;
    }

    @Override
    @Transactional(noRollbackFor = InvalidCredentialsException.class)
    public AuthenticatedSession login(LoginCommand command) {
        Objects.requireNonNull(command, "LoginCommand cannot be null");

        String normalizedEmail = command.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> {
                    securityAuditLogger.logWarn("LOGIN_FAILED", null, null, "Unknown email=" + normalizedEmail);
                    return new InvalidCredentialsException();
                });

        boolean passwordMatches = passwordHasher.matches(command.password(), user.getPasswordHash());
        if (!passwordMatches) {
            if (user.getUserStatus() == UserStatus.ACTIVE) {
                user.recordFailedLoginAttempt(maxFailedAttempts);
                userRepository.save(user);
                if (user.getUserStatus() == UserStatus.LOCKED) {
                    securityAuditLogger.logWarn(
                            "ACCOUNT_LOCKED",
                            user.getUserId().value(),
                            user.getUserId().value(),
                            "Locked after failed attempts email=" + normalizedEmail
                    );
                } else {
                    securityAuditLogger.logWarn(
                            "LOGIN_FAILED",
                            user.getUserId().value(),
                            user.getUserId().value(),
                            "Invalid password attempt=" + user.getFailedLoginAttempts()
                    );
                }
            } else {
                securityAuditLogger.logWarn(
                        "LOGIN_FAILED",
                        user.getUserId().value(),
                        user.getUserId().value(),
                        "Invalid password on non-active account"
                );
            }
            throw new InvalidCredentialsException();
        }

        if (user.getUserStatus() == UserStatus.LOCKED) {
            securityAuditLogger.logWarn(
                    "LOGIN_BLOCKED_INACTIVE",
                    user.getUserId().value(),
                    user.getUserId().value(),
                    "Account is LOCKED"
            );
            throw new UserAccountInactiveException(
                    "La cuenta está bloqueada por múltiples intentos fallidos. Contacta a un administrador."
            );
        }

        if (user.getUserStatus() == UserStatus.DISABLED) {
            securityAuditLogger.logWarn(
                    "LOGIN_BLOCKED_INACTIVE",
                    user.getUserId().value(),
                    user.getUserId().value(),
                    "Account is DISABLED"
            );
            throw new UserAccountInactiveException(
                    "La cuenta se encuentra desactivada. Contacta a un administrador."
            );
        }

        if (user.getFailedLoginAttempts() > 0) {
            user.recordSuccessfulLogin();
            userRepository.save(user);
        }

        securityAuditLogger.logInfo(
                "LOGIN_SUCCESS",
                user.getUserId().value(),
                user.getUserId().value(),
                "mustChangePassword=" + user.isMustChangePassword()
        );

        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);

        return new AuthenticatedSession(
                accessToken,
                refreshToken,
                tokenService.getAccessTokenExpirationSeconds(),
                toUserView(user)
        );
    }

    private static AuthenticatedUserView toUserView(User user) {
        return new AuthenticatedUserView(
                user.getUserId().value(),
                user.getEmployeeId().value(),
                user.getEmail().value(),
                user.getRoles(),
                user.getUserStatus(),
                user.isMustChangePassword()
        );
    }
}
