package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSalaryAdvanceRequest(
        @NotNull(message = "El empleado es obligatorio.")
        UUID employeeId,

        @NotNull(message = "La fecha del adelanto es obligatoria.")
        LocalDate advanceDate,

        @NotNull(message = "El monto del adelanto es obligatorio.")
        @DecimalMin(value = "0.01", message = "El monto del adelanto debe ser mayor a cero.")
        BigDecimal amount,

        @Size(max = 300, message = "Las notas no pueden exceder los 300 caracteres.")
        String notes
) {
}
