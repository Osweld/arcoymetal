package com.arcoymetal.arcobackend.payroll.internal.domain.exception;

public class PayrollCannotBeFinalizedException extends RuntimeException {

    public PayrollCannotBeFinalizedException(String message) {
        super(message);
    }
}
