package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response;

import java.util.List;

public record PagedSalaryAdvancesResponse(
        List<SalaryAdvanceResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious
) {
}
