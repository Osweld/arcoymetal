package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.arcoymetal.arcobackend.shared.infrastructure.security.AuthenticatedUserPrincipal;

final class SecurityActorSupport {

    private SecurityActorSupport() {
    }

    static ActorContext currentActor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUserPrincipal principal) {
            boolean isAdmin = principal.roles().contains("ADMINISTRATOR");
            return new ActorContext(principal.userId(), isAdmin);
        }
        throw new IllegalStateException("No se encontró un usuario autenticado válido en el contexto de seguridad.");
    }

    record ActorContext(UUID userId, boolean isAdmin) {
    }
}
