package com.arcoymetal.arcobackend.timeattendance.internal.application.command;

import java.util.UUID;

public record ApproveAttendanceIncidentCommand(
        UUID incidentId,
        UUID actorUserId
) {
}
