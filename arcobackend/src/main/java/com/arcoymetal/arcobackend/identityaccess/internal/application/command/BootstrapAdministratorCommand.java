package com.arcoymetal.arcobackend.identityaccess.internal.application.command;

public record BootstrapAdministratorCommand(
        String email,
        String firstName,
        String lastName,
        String dui,
        String phoneNumber,
        String districtId
) {
}
