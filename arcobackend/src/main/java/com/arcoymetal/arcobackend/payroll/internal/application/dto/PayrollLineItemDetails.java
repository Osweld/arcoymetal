package com.arcoymetal.arcobackend.payroll.internal.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollConceptCode;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollLineType;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollUnit;

public record PayrollLineItemDetails(
        UUID id,
        int lineOrder,
        PayrollLineType lineType,
        PayrollConceptCode conceptCode,
        String description,
        BigDecimal quantity,
        PayrollUnit unit,
        BigDecimal amount
) {
}
