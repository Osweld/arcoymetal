package com.arcoymetal.arcobackend.identityaccess.internal.application.service;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.ResetUserPasswordCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.ResetUserPasswordResult;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.ResetUserPasswordUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.PasswordHasher;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.TemporaryPasswordGenerator;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.UserRepository;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.User;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.CannotResetOwnPasswordException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResetUserPasswordService implements ResetUserPasswordUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TemporaryPasswordGenerator temporaryPasswordGenerator;
    private final SecurityAuditLogger securityAuditLogger;

    @Override
    @Transactional
    public ResetUserPasswordResult resetPassword(ResetUserPasswordCommand command) {
        Objects.requireNonNull(command, "ResetUserPasswordCommand cannot be null");

        if (command.actorUserId() != null && command.actorUserId().equals(command.targetUserId())) {
            throw new CannotResetOwnPasswordException();
        }

        User user = userRepository.findById(command.targetUserId());
        String temporaryPassword = temporaryPasswordGenerator.generate();

        user.resetPassword(passwordHasher.hash(temporaryPassword));
        userRepository.save(user);
        securityAuditLogger.logInfo(
                "PASSWORD_RESET_BY_ADMIN",
                command.actorUserId(),
                user.getUserId().value(),
                "Temporary password issued and previous sessions revoked"
        );

        return new ResetUserPasswordResult(
                user.getUserId().value(),
                temporaryPassword,
                user.isMustChangePassword()
        );
    }
}
