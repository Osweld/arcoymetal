package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request;

import jakarta.validation.constraints.Size;

public record CancelAttendanceIncidentRequest(
        @Size(max = 500, message = "El motivo de anulación no puede exceder 500 caracteres.")
        String cancellationReason
) {
}
