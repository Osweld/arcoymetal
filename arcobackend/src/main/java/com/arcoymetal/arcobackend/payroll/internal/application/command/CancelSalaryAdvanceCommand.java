package com.arcoymetal.arcobackend.payroll.internal.application.command;

import java.util.UUID;

public record CancelSalaryAdvanceCommand(
        UUID advanceId,
        UUID cancelledByUserId,
        String reason
) {
}
