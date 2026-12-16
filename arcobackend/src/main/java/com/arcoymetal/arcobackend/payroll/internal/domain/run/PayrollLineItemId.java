package com.arcoymetal.arcobackend.payroll.internal.domain.run;

import java.util.Objects;
import java.util.UUID;

public record PayrollLineItemId(UUID value) {

    public PayrollLineItemId {
        Objects.requireNonNull(value, "PayrollLineItemId value cannot be null");
    }

    public static PayrollLineItemId generate() {
        return new PayrollLineItemId(UUID.randomUUID());
    }
}
