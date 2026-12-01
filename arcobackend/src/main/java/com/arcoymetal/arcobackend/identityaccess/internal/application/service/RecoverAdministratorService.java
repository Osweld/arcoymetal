package com.arcoymetal.arcobackend.identityaccess.internal.application.service;

import java.util.Locale;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.ResetUserPasswordResult;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.RecoverAdministratorUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.PasswordHasher;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.TemporaryPasswordGenerator;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.UserRepository;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.User;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.UserNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecoverAdministratorService implements RecoverAdministratorUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TemporaryPasswordGenerator temporaryPasswordGenerator;
    private final SecurityAuditLogger securityAuditLogger;

    @Override
    @Transactional
    public ResetUserPasswordResult recoverAdministratorByEmail(String email) {
        Objects.requireNonNull(email, "Email cannot be null");
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + normalizedEmail));

        String temporaryPassword = temporaryPasswordGenerator.generate();
        user.recoverAsAdministrator(passwordHasher.hash(temporaryPassword));
        userRepository.save(user);
        securityAuditLogger.logInfo(
                "ADMIN_RECOVERED_CLI",
                null,
                user.getUserId().value(),
                "Administrator recovered via offline CLI email=" + normalizedEmail
        );

        return new ResetUserPasswordResult(
                user.getUserId().value(),
                temporaryPassword,
                user.isMustChangePassword()
        );
    }
}
