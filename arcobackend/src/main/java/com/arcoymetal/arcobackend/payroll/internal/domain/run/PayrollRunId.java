package com.arcoymetal.arcobackend.payroll.internal.domain.run;

import java.util.Objects;
import java.util.UUID;

public record PayrollRunId(UUID value) {

    public PayrollRunId {
        Objects.requireNonNull(value, "PayrollRunId value cannot be null");
    }

    public static PayrollRunId generate() {
        return new PayrollRunId(UUID.randomUUID());
    }
}
