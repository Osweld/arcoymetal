package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

class ProductionSecurityValidatorTest {

    private static final String VALID_PROD_SECRET = "prod-super-strong-jwt-secret-key-at-least-32-bytes-long-9999";

    @Test
    void shouldPassWithValidProductionSecuritySettings() {
        SecurityProperties props = new SecurityProperties(
                new SecurityProperties.Jwt(VALID_PROD_SECRET, 900L, 604800L),
                new SecurityProperties.Cookie("arco_refresh_token", true, "Lax"),
                new SecurityProperties.Cors(List.of("https://erp.arcoymetal.com.sv")),
                new SecurityProperties.Login(5)
        );

        assertThatCode(() -> new ProductionSecurityValidator(props).validate())
                .doesNotThrowAnyException();
    }

    @Test
    void shouldFailFastWhenDevDefaultJwtSecretIsUsedInProduction() {
        SecurityProperties props = new SecurityProperties(
                new SecurityProperties.Jwt(SecurityProperties.DEV_DEFAULT_JWT_SECRET, 900L, 604800L),
                new SecurityProperties.Cookie("arco_refresh_token", true, "Lax"),
                new SecurityProperties.Cors(List.of("https://erp.arcoymetal.com.sv")),
                new SecurityProperties.Login(5)
        );

        assertThatThrownBy(() -> new ProductionSecurityValidator(props).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("secreto JWT por defecto");
    }

    @Test
    void shouldFailFastWhenCookieSecureIsFalseOrCorsContainsLocalhost() {
        SecurityProperties insecureCookieProps = new SecurityProperties(
                new SecurityProperties.Jwt(VALID_PROD_SECRET, 900L, 604800L),
                new SecurityProperties.Cookie("arco_refresh_token", false, "Lax"),
                new SecurityProperties.Cors(List.of("https://erp.arcoymetal.com.sv")),
                new SecurityProperties.Login(5)
        );
        assertThatThrownBy(() -> new ProductionSecurityValidator(insecureCookieProps).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cookie.secure");

        SecurityProperties localhostCorsProps = new SecurityProperties(
                new SecurityProperties.Jwt(VALID_PROD_SECRET, 900L, 604800L),
                new SecurityProperties.Cookie("arco_refresh_token", true, "Lax"),
                new SecurityProperties.Cors(List.of("http://localhost:4200")),
                new SecurityProperties.Login(5)
        );
        assertThatThrownBy(() -> new ProductionSecurityValidator(localhostCorsProps).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("localhost");

        SecurityProperties emptyCorsProps = new SecurityProperties(
                new SecurityProperties.Jwt(VALID_PROD_SECRET, 900L, 604800L),
                new SecurityProperties.Cookie("arco_refresh_token", true, "Lax"),
                new SecurityProperties.Cors(List.of()),
                new SecurityProperties.Login(5)
        );
        assertThatThrownBy(() -> new ProductionSecurityValidator(emptyCorsProps).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ARCO_CORS_ALLOWED_ORIGINS");
    }
}
