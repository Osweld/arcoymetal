package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.arcoymetal.arcobackend.shared.infrastructure.security.AuthenticatedUserPrincipal;

final class PayrollSecurityActorSupport {

    private PayrollSecurityActorSupport() {
    }

    static UUID currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUserPrincipal principal) {
            return principal.userId();
        }
        throw new IllegalStateException("No se encontró un usuario autenticado válido en el contexto de seguridad.");
    }
}
