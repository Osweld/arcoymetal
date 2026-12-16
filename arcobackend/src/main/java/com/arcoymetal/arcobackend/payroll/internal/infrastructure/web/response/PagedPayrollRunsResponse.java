package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response;

import java.util.List;

public record PagedPayrollRunsResponse(
        List<PayrollRunSummaryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious
) {
}
