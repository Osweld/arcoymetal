package com.arcoymetal.arcobackend.payroll.internal.domain.exception;

import java.util.UUID;

public class SalaryAdvanceNotFoundException extends RuntimeException {

    public SalaryAdvanceNotFoundException(UUID advanceId) {
        super("No se encontró el adelanto salarial con ID: " + advanceId);
    }
}
