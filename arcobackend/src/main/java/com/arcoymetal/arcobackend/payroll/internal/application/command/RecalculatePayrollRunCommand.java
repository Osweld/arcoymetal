package com.arcoymetal.arcobackend.payroll.internal.application.command;

import java.util.UUID;

public record RecalculatePayrollRunCommand(UUID payrollRunId) {
}
