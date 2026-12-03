package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateHolidayRequest(
        @NotNull(message = "La fecha del día de asueto es obligatoria.")
        LocalDate holidayDate,

        @NotBlank(message = "El nombre del día de asueto es obligatorio.")
        @Size(max = 120, message = "El nombre no puede exceder 120 caracteres.")
        String name,

        @Size(max = 500, message = "La descripción no puede exceder 500 caracteres.")
        String description
) {
}
