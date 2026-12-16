package com.arcoymetal.arcobackend.payroll.internal.application.command;

import java.util.UUID;

public record FinalizePayrollRunCommand(
        UUID payrollRunId,
        UUID finalizedByUserId
) {
}
