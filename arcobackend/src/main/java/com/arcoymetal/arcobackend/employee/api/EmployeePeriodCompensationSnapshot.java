package com.arcoymetal.arcobackend.employee.api;

import java.util.List;
import java.util.UUID;

public record EmployeePeriodCompensationSnapshot(
        UUID employeeId,
        String fullName,
        String dui,
        String nit,
        String isss,
        String nup,
        String pensionFundInstitution,
        List<PayrollCompensationTranche> tranches
) {
}
