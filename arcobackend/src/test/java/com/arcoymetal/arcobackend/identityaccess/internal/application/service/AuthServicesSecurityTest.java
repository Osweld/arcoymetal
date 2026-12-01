package com.arcoymetal.arcobackend.identityaccess.internal.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.ChangePasswordCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.command.LoginCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.PasswordHasher;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.TokenService;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.UserRepository;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.User;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.InvalidCredentialsException;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.UserAccountInactiveException;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.Email;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.EmployeeId;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.PasswordHash;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.Role;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.UserId;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.UserStatus;

class AuthServicesSecurityTest {

    private User createUser(UserStatus status, long tokenVersion) {
        return User.reconstitute(
                new UserId(UUID.randomUUID()),
                new EmployeeId(UUID.randomUUID()),
                new PasswordHash("$2a$10$7EqJtq98hPqEX7fNZaFWoOHi6M1Q9R8T5uV2wX3yZ4aB5cD6eF7gH"),
                new Email("user@arcoymetal.com.sv"),
                Set.of(Role.MANAGER),
                status,
                false,
                tokenVersion,
                0
        );
    }

    @Test
    void changePasswordShouldRejectInactiveOrLockedUser() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordHasher passwordHasher = mock(PasswordHasher.class);
        TokenService tokenService = mock(TokenService.class);
        SecurityAuditLogger auditLogger = mock(SecurityAuditLogger.class);
        ChangePasswordService service = new ChangePasswordService(
                userRepository, passwordHasher, tokenService, auditLogger
        );

        User disabledUser = createUser(UserStatus.DISABLED, 1L);
        when(userRepository.findById(disabledUser.getUserId().value())).thenReturn(disabledUser);

        ChangePasswordCommand command = new ChangePasswordCommand(
                disabledUser.getUserId().value(),
                "Current123",
                "NewPass456"
        );

        assertThatThrownBy(() -> service.changePassword(command))
                .isInstanceOf(UserAccountInactiveException.class);

        verify(userRepository, never()).save(any());
        verify(tokenService, never()).generateAccessToken(any());
    }

    @Test
    void logoutWithStaleRefreshTokenVersionShouldNotRevokeActiveSessions() {
        UserRepository userRepository = mock(UserRepository.class);
        TokenService tokenService = mock(TokenService.class);
        SecurityAuditLogger auditLogger = mock(SecurityAuditLogger.class);
        LogoutService service = new LogoutService(userRepository, tokenService, auditLogger);

        User user = createUser(UserStatus.ACTIVE, 5L);
        when(tokenService.parseAndValidateRefreshToken("stale-refresh"))
                .thenReturn(new TokenService.RefreshTokenClaims(user.getUserId().value(), 2L));
        when(userRepository.findOptionalById(user.getUserId().value()))
                .thenReturn(Optional.of(user));

        service.logout(null, "stale-refresh");

        assertThat(user.getTokenVersion()).isEqualTo(5L);
        verify(userRepository, never()).save(any());
    }

    @Test
    void logoutWithMatchingRefreshTokenVersionShouldRevokeSessions() {
        UserRepository userRepository = mock(UserRepository.class);
        TokenService tokenService = mock(TokenService.class);
        SecurityAuditLogger auditLogger = mock(SecurityAuditLogger.class);
        LogoutService service = new LogoutService(userRepository, tokenService, auditLogger);

        User user = createUser(UserStatus.ACTIVE, 5L);
        when(tokenService.parseAndValidateRefreshToken("valid-refresh"))
                .thenReturn(new TokenService.RefreshTokenClaims(user.getUserId().value(), 5L));
        when(userRepository.findOptionalById(user.getUserId().value()))
                .thenReturn(Optional.of(user));

        service.logout(null, "valid-refresh");

        assertThat(user.getTokenVersion()).isEqualTo(6L);
        verify(userRepository).save(user);
    }

    @Test
    void loginShouldNotEnumerateLockedOrDisabledAccountOnWrongPassword() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordHasher passwordHasher = mock(PasswordHasher.class);
        TokenService tokenService = mock(TokenService.class);
        SecurityAuditLogger auditLogger = mock(SecurityAuditLogger.class);
        LoginService service = new LoginService(userRepository, passwordHasher, tokenService, auditLogger, 5);

        User lockedUser = createUser(UserStatus.LOCKED, 1L);
        when(userRepository.findByEmail("user@arcoymetal.com.sv")).thenReturn(Optional.of(lockedUser));
        when(passwordHasher.matches("WrongPass1", lockedUser.getPasswordHash())).thenReturn(false);
        when(passwordHasher.matches("CorrectPass1", lockedUser.getPasswordHash())).thenReturn(true);

        // Wrong password returns generic InvalidCredentialsException (401), not UserAccountInactiveException (403)
        assertThatThrownBy(() -> service.login(new LoginCommand("user@arcoymetal.com.sv", "WrongPass1")))
                .isInstanceOf(InvalidCredentialsException.class);

        // Correct password reveals account is locked (403)
        assertThatThrownBy(() -> service.login(new LoginCommand("user@arcoymetal.com.sv", "CorrectPass1")))
                .isInstanceOf(UserAccountInactiveException.class);
    }
}
