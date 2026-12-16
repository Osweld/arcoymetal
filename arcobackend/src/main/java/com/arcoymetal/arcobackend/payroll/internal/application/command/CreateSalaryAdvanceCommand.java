package com.arcoymetal.arcobackend.payroll.internal.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateSalaryAdvanceCommand(
        UUID employeeId,
        LocalDate advanceDate,
        BigDecimal amount,
        String notes
) {
}
