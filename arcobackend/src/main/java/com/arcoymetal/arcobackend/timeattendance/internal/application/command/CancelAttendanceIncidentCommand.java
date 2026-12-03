package com.arcoymetal.arcobackend.timeattendance.internal.application.command;

import java.util.UUID;

public record CancelAttendanceIncidentCommand(
        UUID incidentId,
        String cancellationReason,
        UUID actorUserId,
        boolean actorIsAdmin
) {
}
