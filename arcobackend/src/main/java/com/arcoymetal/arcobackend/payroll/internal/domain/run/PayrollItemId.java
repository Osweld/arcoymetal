package com.arcoymetal.arcobackend.payroll.internal.domain.run;

import java.util.Objects;
import java.util.UUID;

public record PayrollItemId(UUID value) {

    public PayrollItemId {
        Objects.requireNonNull(value, "PayrollItemId value cannot be null");
    }

    public static PayrollItemId generate() {
        return new PayrollItemId(UUID.randomUUID());
    }
}
