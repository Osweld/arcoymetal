package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@Profile("prod")
@RequiredArgsConstructor
public class ProductionSecurityValidator implements InitializingBean {

    private final SecurityProperties securityProperties;

    @Override
    public void afterPropertiesSet() {
        validate();
    }

    public void validate() {
        String secret = securityProperties.jwt().secret();
        if (secret == null || secret.isBlank() || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "En producción ARCO_JWT_SECRET es obligatorio y debe tener al menos 32 bytes."
            );
        }
        if (SecurityProperties.DEV_DEFAULT_JWT_SECRET.equals(secret)) {
            throw new IllegalStateException(
                    "En producción no se permite usar el secreto JWT por defecto de desarrollo."
            );
        }
        if (!securityProperties.cookie().secure()) {
            throw new IllegalStateException(
                    "En producción arco.security.cookie.secure debe estar habilitado (true)."
            );
        }
        if (securityProperties.cors().allowedOrigins().isEmpty()) {
            throw new IllegalStateException(
                    "En producción ARCO_CORS_ALLOWED_ORIGINS es obligatorio y no puede estar vacío."
            );
        }
        boolean hasLocalhost = securityProperties.cors().allowedOrigins().stream()
                .map(origin -> origin.toLowerCase(Locale.ROOT))
                .anyMatch(origin -> origin.contains("localhost") || origin.contains("127.0.0.1"));
        if (hasLocalhost) {
            throw new IllegalStateException(
                    "En producción ARCO_CORS_ALLOWED_ORIGINS no puede incluir orígenes localhost/127.0.0.1."
            );
        }
    }
}
