package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.request;

import jakarta.validation.constraints.Size;

public record CancelSalaryAdvanceRequest(
        @Size(max = 300, message = "El motivo de anulación no puede exceder los 300 caracteres.")
        String reason
) {
}
