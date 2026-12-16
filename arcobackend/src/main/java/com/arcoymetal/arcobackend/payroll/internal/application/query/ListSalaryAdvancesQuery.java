package com.arcoymetal.arcobackend.payroll.internal.application.query;

import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvanceStatus;

public record ListSalaryAdvancesQuery(
        UUID employeeId,
        SalaryAdvanceStatus status,
        int page,
        int size
) {
    public ListSalaryAdvancesQuery {
        if (page < 0) {
            page = 0;
        }
        if (size <= 0 || size > 100) {
            size = 20;
        }
    }
}
