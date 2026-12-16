package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.request;

import java.time.LocalDate;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePayrollRunRequest(
        @NotNull(message = "La fecha de inicio del periodo es obligatoria.")
        LocalDate periodStart,

        @NotNull(message = "La fecha de fin del periodo es obligatoria.")
        LocalDate periodEnd,

        @NotNull(message = "La periodicidad es obligatoria.")
        PayrollFrequency frequency,

        @NotBlank(message = "La descripción de la planilla es obligatoria.")
        @Size(max = 200, message = "La descripción no puede exceder los 200 caracteres.")
        String description
) {
}
