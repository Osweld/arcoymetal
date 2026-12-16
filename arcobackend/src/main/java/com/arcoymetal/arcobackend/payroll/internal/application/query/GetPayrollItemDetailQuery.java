package com.arcoymetal.arcobackend.payroll.internal.application.query;

import java.util.UUID;

public record GetPayrollItemDetailQuery(
        UUID payrollRunId,
        UUID payrollItemId
) {
}
