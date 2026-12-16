package com.arcoymetal.arcobackend.payroll.internal.domain.advance;

import java.util.Objects;
import java.util.UUID;

public record SalaryAdvanceId(UUID value) {

    public SalaryAdvanceId {
        Objects.requireNonNull(value, "SalaryAdvanceId value cannot be null");
    }

    public static SalaryAdvanceId generate() {
        return new SalaryAdvanceId(UUID.randomUUID());
    }
}
