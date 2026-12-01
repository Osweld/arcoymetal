package com.arcoymetal.arcobackend.identityaccess.internal.application.service;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.ChangePasswordCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.AuthenticatedSession;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.AuthenticatedUserView;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.ChangePasswordUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.PasswordHasher;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.TokenService;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.UserRepository;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.User;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.InvalidCurrentPasswordException;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.SamePasswordNotAllowedException;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.UserAccountInactiveException;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.UserStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChangePasswordService implements ChangePasswordUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenService tokenService;
    private final SecurityAuditLogger securityAuditLogger;

    @Override
    @Transactional
    public AuthenticatedSession changePassword(ChangePasswordCommand command) {
        Objects.requireNonNull(command, "ChangePasswordCommand cannot be null");

        User user = userRepository.findById(command.userId());

        if (user.getUserStatus() != UserStatus.ACTIVE) {
            throw new UserAccountInactiveException("La cuenta de usuario no se encuentra activa.");
        }

        if (!passwordHasher.matches(command.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCurrentPasswordException();
        }

        if (passwordHasher.matches(command.newPassword(), user.getPasswordHash())) {
            throw new SamePasswordNotAllowedException();
        }

        user.changePassword(passwordHasher.hash(command.newPassword()));
        userRepository.save(user);
        securityAuditLogger.logInfo("PASSWORD_CHANGED", user.getUserId().value(), user.getUserId().value(), "Self-service password change");

        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);

        return new AuthenticatedSession(
                accessToken,
                refreshToken,
                tokenService.getAccessTokenExpirationSeconds(),
                new AuthenticatedUserView(
                        user.getUserId().value(),
                        user.getEmployeeId().value(),
                        user.getEmail().value(),
                        user.getRoles(),
                        user.getUserStatus(),
                        user.isMustChangePassword()
                )
        );
    }
}
