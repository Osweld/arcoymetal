package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectAttendanceIncidentRequest(
        @NotBlank(message = "El motivo de rechazo es obligatorio.")
        @Size(max = 500, message = "El motivo de rechazo no puede exceder 500 caracteres.")
        String rejectionReason
) {
}
