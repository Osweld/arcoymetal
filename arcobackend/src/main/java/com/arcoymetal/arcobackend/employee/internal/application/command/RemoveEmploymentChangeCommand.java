package com.arcoymetal.arcobackend.employee.internal.application.command;

import java.util.Objects;
import java.util.UUID;

public record RemoveEmploymentChangeCommand(
        UUID employmentPeriodId,
        UUID employmentChangeId,
        String reason,
        UUID actorUserId
) {
    public RemoveEmploymentChangeCommand {
        Objects.requireNonNull(employmentPeriodId, "Employment period ID cannot be null");
        Objects.requireNonNull(employmentChangeId, "Employment change ID cannot be null");
        if (reason == null || reason.trim().length() < 5 || reason.trim().length() > 255) {
            throw new IllegalArgumentException("El motivo de eliminación es obligatorio (entre 5 y 255 caracteres).");
        }
        reason = reason.trim();
    }
}
