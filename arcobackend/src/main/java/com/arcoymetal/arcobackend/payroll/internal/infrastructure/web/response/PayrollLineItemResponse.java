package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response;

import java.math.BigDecimal;
import java.util.UUID;

public record PayrollLineItemResponse(
        UUID id,
        int lineOrder,
        String lineType,
        String conceptCode,
        String description,
        BigDecimal quantity,
        String unit,
        BigDecimal amount
) {
}
