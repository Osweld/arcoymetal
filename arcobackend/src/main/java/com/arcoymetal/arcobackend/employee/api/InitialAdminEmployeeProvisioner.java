package com.arcoymetal.arcobackend.employee.api;

import java.util.UUID;

public interface InitialAdminEmployeeProvisioner {

    UUID provisionIfAbsent(BootstrapEmployeeData data);

    record BootstrapEmployeeData(
            String firstName,
            String lastName,
            String email,
            String dui,
            String phoneNumber,
            String districtId
    ) {
    }
}
