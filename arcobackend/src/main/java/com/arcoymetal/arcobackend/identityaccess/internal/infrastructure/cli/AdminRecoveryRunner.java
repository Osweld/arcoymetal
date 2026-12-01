package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.cli;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.ResetUserPasswordResult;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.RecoverAdministratorUseCase;

@Component
@ConditionalOnProperty(prefix = "arco.recovery", name = "reset-admin-email")
public class AdminRecoveryRunner implements ApplicationRunner {

    private final RecoverAdministratorUseCase recoverAdministratorUseCase;
    private final String adminEmail;

    public AdminRecoveryRunner(
            RecoverAdministratorUseCase recoverAdministratorUseCase,
            @Value("${arco.recovery.reset-admin-email}") String adminEmail
    ) {
        this.recoverAdministratorUseCase = recoverAdministratorUseCase;
        this.adminEmail = adminEmail;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (adminEmail == null || adminEmail.isBlank()) {
            throw new IllegalArgumentException("--arco.recovery.reset-admin-email no puede estar vacío.");
        }

        ResetUserPasswordResult result = recoverAdministratorUseCase.recoverAdministratorByEmail(adminEmail);

        System.out.println("==================================================================");
        System.out.println("  RECUPERACION DE ADMINISTRADOR — ARCO & METAL MECANICA");
        System.out.println("==================================================================");
        System.out.println("  Cuenta recuperada   : " + adminEmail.trim());
        System.out.println("  Rol garantizado     : ADMINISTRATOR (estado ACTIVE)");
        System.out.println("  Contraseña temporal : " + result.temporaryPassword());
        System.out.println("  Cambio obligatorio  : SI (se exigira al iniciar sesion)");
        System.out.println("  Sesiones previas    : REVOCADAS");
        System.out.println("==================================================================");
    }
}
