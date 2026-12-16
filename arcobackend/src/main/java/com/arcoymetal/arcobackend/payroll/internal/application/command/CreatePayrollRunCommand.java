package com.arcoymetal.arcobackend.payroll.internal.application.command;

import java.time.LocalDate;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;

public record CreatePayrollRunCommand(
        LocalDate periodStart,
        LocalDate periodEnd,
        PayrollFrequency frequency,
        String description
) {
}
