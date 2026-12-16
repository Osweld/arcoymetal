package com.arcoymetal.arcobackend.payroll.internal.domain.run;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record PayrollLineItem(
        PayrollLineItemId id,
        int lineOrder,
        PayrollLineType lineType,
        PayrollConceptCode conceptCode,
        String description,
        BigDecimal quantity,
        PayrollUnit unit,
        BigDecimal amount
) {

    public PayrollLineItem {
        Objects.requireNonNull(id, "PayrollLineItem id cannot be null");
        if (lineOrder < 0) {
            throw new IllegalArgumentException("lineOrder cannot be negative");
        }
        Objects.requireNonNull(lineType, "lineType cannot be null");
        Objects.requireNonNull(conceptCode, "conceptCode cannot be null");
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description cannot be blank");
        }
        description = description.trim();
        if (description.length() > 255) {
            throw new IllegalArgumentException("description cannot exceed 255 characters");
        }
        Objects.requireNonNull(quantity, "quantity cannot be null");
        if (quantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("quantity cannot be negative");
        }
        quantity = quantity.setScale(2, RoundingMode.HALF_UP);
        Objects.requireNonNull(unit, "unit cannot be null");
        Objects.requireNonNull(amount, "amount cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("amount cannot be negative");
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static PayrollLineItem create(
            int lineOrder,
            PayrollLineType lineType,
            PayrollConceptCode conceptCode,
            String description,
            BigDecimal quantity,
            PayrollUnit unit,
            BigDecimal amount
    ) {
        return new PayrollLineItem(
                PayrollLineItemId.generate(),
                lineOrder,
                lineType,
                conceptCode,
                description,
                quantity,
                unit,
                amount
        );
    }
}
