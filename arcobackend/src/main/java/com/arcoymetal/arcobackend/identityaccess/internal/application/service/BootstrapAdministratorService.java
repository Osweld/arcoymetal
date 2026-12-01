package com.arcoymetal.arcobackend.identityaccess.internal.application.service;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.InitialAdminEmployeeProvisioner;
import com.arcoymetal.arcobackend.identityaccess.internal.application.command.BootstrapAdministratorCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.BootstrapAdministratorResult;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.BootstrapAdministratorUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.PasswordHasher;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.TemporaryPasswordGenerator;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.UserRepository;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.User;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.Email;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.EmployeeId;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.PasswordHash;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.Role;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.UserId;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BootstrapAdministratorService implements BootstrapAdministratorUseCase {

    private final UserRepository userRepository;
    private final InitialAdminEmployeeProvisioner employeeProvisioner;
    private final PasswordHasher passwordHasher;
    private final TemporaryPasswordGenerator temporaryPasswordGenerator;
    private final SecurityAuditLogger securityAuditLogger;

    @Override
    @Transactional
    public BootstrapAdministratorResult bootstrapIfNoActiveAdministrator(BootstrapAdministratorCommand command) {
        Objects.requireNonNull(command, "BootstrapAdministratorCommand cannot be null");

        if (command.email() == null || command.email().isBlank()) {
            throw new IllegalArgumentException("--arco.bootstrap.admin-email no puede estar vacío.");
        }

        String normalizedEmail = command.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.countActiveByRole(Role.ADMINISTRATOR) > 0) {
            securityAuditLogger.logInfo(
                    "ADMIN_BOOTSTRAP_SKIPPED",
                    null,
                    null,
                    "Active ADMINISTRATOR already exists; bootstrap skipped for email=" + normalizedEmail
            );
            return new BootstrapAdministratorResult(false, null, null, normalizedEmail, null);
        }

        UUID employeeId = employeeProvisioner.provisionIfAbsent(
                new InitialAdminEmployeeProvisioner.BootstrapEmployeeData(
                        command.firstName(),
                        command.lastName(),
                        normalizedEmail,
                        command.dui(),
                        command.phoneNumber(),
                        command.districtId()
                )
        );

        String temporaryPassword = temporaryPasswordGenerator.generate();
        PasswordHash passwordHash = passwordHasher.hash(temporaryPassword);

        UserId userId = UserId.generate();
        User admin = User.create(
                userId,
                new EmployeeId(employeeId),
                passwordHash,
                new Email(normalizedEmail),
                Set.of(Role.ADMINISTRATOR)
        );
        userRepository.save(admin);

        securityAuditLogger.logInfo(
                "ADMIN_BOOTSTRAPPED_CLI",
                null,
                userId.value(),
                "Initial ADMINISTRATOR bootstrapped with mustChangePassword=true email=" + normalizedEmail
        );

        return new BootstrapAdministratorResult(
                true,
                userId.value(),
                employeeId,
                normalizedEmail,
                temporaryPassword
        );
    }
}
