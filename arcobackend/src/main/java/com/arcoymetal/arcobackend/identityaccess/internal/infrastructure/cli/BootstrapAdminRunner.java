package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.cli;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.BootstrapAdministratorCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.BootstrapAdministratorResult;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.BootstrapAdministratorUseCase;

@Component
@ConditionalOnProperty(prefix = "arco.bootstrap", name = "init-admin", havingValue = "true")
public class BootstrapAdminRunner implements ApplicationRunner {

    private final BootstrapAdministratorUseCase bootstrapAdministratorUseCase;
    private final String adminEmail;
    private final String firstName;
    private final String lastName;
    private final String dui;
    private final String phoneNumber;
    private final String districtId;

    public BootstrapAdminRunner(
            BootstrapAdministratorUseCase bootstrapAdministratorUseCase,
            @Value("${arco.bootstrap.admin-email:}") String adminEmail,
            @Value("${arco.bootstrap.admin-first-name:Administrador}") String firstName,
            @Value("${arco.bootstrap.admin-last-name:Principal}") String lastName,
            @Value("${arco.bootstrap.admin-dui:000000001}") String dui,
            @Value("${arco.bootstrap.admin-phone:70000000}") String phoneNumber,
            @Value("${arco.bootstrap.admin-district-id:SA3402}") String districtId
    ) {
        this.bootstrapAdministratorUseCase = bootstrapAdministratorUseCase;
        this.adminEmail = adminEmail;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dui = dui;
        this.phoneNumber = phoneNumber;
        this.districtId = districtId;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (adminEmail == null || adminEmail.isBlank()) {
            throw new IllegalArgumentException("--arco.bootstrap.admin-email es obligatorio cuando --arco.bootstrap.init-admin=true.");
        }

        BootstrapAdministratorResult result = bootstrapAdministratorUseCase.bootstrapIfNoActiveAdministrator(
                new BootstrapAdministratorCommand(
                        adminEmail,
                        firstName,
                        lastName,
                        dui,
                        phoneNumber,
                        districtId
                )
        );

        System.out.println("==================================================================");
        System.out.println("  ARRANQUE INICIAL DE ADMINISTRADOR — ARCO & METAL MECANICA");
        System.out.println("==================================================================");
        if (!result.created()) {
            System.out.println("  Estado              : OMITIDO (ya existe un ADMINISTRATOR activo)");
            System.out.println("==================================================================");
            return;
        }
        System.out.println("  Cuenta creada       : " + result.email());
        System.out.println("  Rol asignado        : ADMINISTRATOR (estado ACTIVE)");
        System.out.println("  Contraseña temporal : " + result.temporaryPassword());
        System.out.println("  Cambio obligatorio  : SI (se exigira al iniciar sesion)");
        System.out.println("==================================================================");
    }
}
