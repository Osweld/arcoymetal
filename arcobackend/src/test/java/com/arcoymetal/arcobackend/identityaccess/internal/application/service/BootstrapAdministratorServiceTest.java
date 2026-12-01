package com.arcoymetal.arcobackend.identityaccess.internal.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.arcoymetal.arcobackend.employee.api.InitialAdminEmployeeProvisioner;
import com.arcoymetal.arcobackend.identityaccess.internal.application.command.BootstrapAdministratorCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.BootstrapAdministratorResult;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.PasswordHasher;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.TemporaryPasswordGenerator;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.UserRepository;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.User;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.PasswordHash;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.Role;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.UserStatus;

class BootstrapAdministratorServiceTest {

    private static final String BCRYPT_HASH = "$2a$10$7EqJtq98hPqEX7fNZaFWoOHi6M1Q9R8T5uV2wX3yZ4aB5cD6eF7gH";

    @Test
    void shouldCreateEmployeeAndAdministratorWithMustChangePasswordOnCleanDatabase() {
        UserRepository userRepository = mock(UserRepository.class);
        InitialAdminEmployeeProvisioner provisioner = mock(InitialAdminEmployeeProvisioner.class);
        PasswordHasher passwordHasher = mock(PasswordHasher.class);
        TemporaryPasswordGenerator passwordGenerator = mock(TemporaryPasswordGenerator.class);
        SecurityAuditLogger auditLogger = mock(SecurityAuditLogger.class);

        UUID employeeId = UUID.randomUUID();
        when(userRepository.countActiveByRole(Role.ADMINISTRATOR)).thenReturn(0L);
        when(provisioner.provisionIfAbsent(any())).thenReturn(employeeId);
        when(passwordGenerator.generate()).thenReturn("TempAdmin99!");
        when(passwordHasher.hash("TempAdmin99!")).thenReturn(new PasswordHash(BCRYPT_HASH));

        BootstrapAdministratorService service = new BootstrapAdministratorService(
                userRepository,
                provisioner,
                passwordHasher,
                passwordGenerator,
                auditLogger
        );

        BootstrapAdministratorResult result = service.bootstrapIfNoActiveAdministrator(
                new BootstrapAdministratorCommand(
                        "Admin@ArcoYMetal.com.sv",
                        "Administrador",
                        "Principal",
                        "000000001",
                        "70000000",
                        "SA3402"
                )
        );

        assertThat(result.created()).isTrue();
        assertThat(result.employeeId()).isEqualTo(employeeId);
        assertThat(result.email()).isEqualTo("admin@arcoymetal.com.sv");
        assertThat(result.temporaryPassword()).isEqualTo("TempAdmin99!");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertThat(saved.getRoles()).containsExactly(Role.ADMINISTRATOR);
        assertThat(saved.getUserStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(saved.isMustChangePassword()).isTrue();
    }

    @Test
    void shouldBeIdempotentAndSkipWhenActiveAdministratorAlreadyExists() {
        UserRepository userRepository = mock(UserRepository.class);
        InitialAdminEmployeeProvisioner provisioner = mock(InitialAdminEmployeeProvisioner.class);
        PasswordHasher passwordHasher = mock(PasswordHasher.class);
        TemporaryPasswordGenerator passwordGenerator = mock(TemporaryPasswordGenerator.class);
        SecurityAuditLogger auditLogger = mock(SecurityAuditLogger.class);

        when(userRepository.countActiveByRole(Role.ADMINISTRATOR)).thenReturn(1L);

        BootstrapAdministratorService service = new BootstrapAdministratorService(
                userRepository,
                provisioner,
                passwordHasher,
                passwordGenerator,
                auditLogger
        );

        BootstrapAdministratorResult result = service.bootstrapIfNoActiveAdministrator(
                new BootstrapAdministratorCommand(
                        "admin@arcoymetal.com.sv",
                        "Administrador",
                        "Principal",
                        "000000001",
                        "70000000",
                        "SA3402"
                )
        );

        assertThat(result.created()).isFalse();
        assertThat(result.temporaryPassword()).isNull();
        verify(provisioner, never()).provisionIfAbsent(any());
        verify(userRepository, never()).save(any());
    }
}
