package com.arcoymetal.arcobackend.payroll.internal.application.query;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollStatus;

public record ListPayrollRunsQuery(
        PayrollStatus status,
        PayrollFrequency frequency,
        Integer year,
        int page,
        int size
) {
    public ListPayrollRunsQuery {
        if (page < 0) {
            page = 0;
        }
        if (size <= 0 || size > 100) {
            size = 20;
        }
    }
}
