package com.arcoymetal.arcobackend.employee.api;

import java.util.UUID;

public record EmployeeBasicInfo(
        UUID employeeId,
        String fullName,
        String dui
) {
}
