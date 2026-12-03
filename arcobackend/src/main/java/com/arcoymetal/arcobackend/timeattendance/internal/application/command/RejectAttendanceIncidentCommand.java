package com.arcoymetal.arcobackend.timeattendance.internal.application.command;

import java.util.UUID;

public record RejectAttendanceIncidentCommand(
        UUID incidentId,
        String rejectionReason,
        UUID actorUserId
) {
}
