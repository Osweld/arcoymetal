package com.arcoymetal.arcobackend.identityaccess.internal.application.dto;

import java.util.UUID;

public record BootstrapAdministratorResult(
        boolean created,
        UUID userId,
        UUID employeeId,
        String email,
        String temporaryPassword
) {
}
