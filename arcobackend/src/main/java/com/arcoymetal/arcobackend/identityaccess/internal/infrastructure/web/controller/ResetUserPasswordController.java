package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.ResetUserPasswordCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.ResetUserPasswordResult;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.ResetUserPasswordUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.web.response.ResetUserPasswordResponse;
import com.arcoymetal.arcobackend.shared.infrastructure.security.AuthenticatedUserPrincipal;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class ResetUserPasswordController {

    private final ResetUserPasswordUseCase resetUserPasswordUseCase;

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<ResetUserPasswordResponse> resetPassword(@PathVariable UUID id) {
        UUID actorUserId = resolveActorUserId();
        ResetUserPasswordResult result = resetUserPasswordUseCase.resetPassword(
                new ResetUserPasswordCommand(id, actorUserId)
        );
        return ResponseEntity.ok(new ResetUserPasswordResponse(
                result.userId(),
                result.temporaryPassword(),
                result.mustChangePassword()
        ));
    }

    private static UUID resolveActorUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUserPrincipal principal) {
            return principal.userId();
        }
        return null;
    }
}
