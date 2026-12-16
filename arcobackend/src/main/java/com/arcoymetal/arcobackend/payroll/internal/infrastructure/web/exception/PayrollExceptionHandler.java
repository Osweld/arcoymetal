package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.exception;

import java.time.Instant;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.arcoymetal.arcobackend.payroll.internal.domain.exception.InvalidSalaryAdvanceStateException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollAlreadyFinalizedException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollCannotBeFinalizedException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollItemNotFoundException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollPeriodOverlapException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollRunNotFoundException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.SalaryAdvanceLockedByPayrollException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.SalaryAdvanceNotFoundException;
import com.arcoymetal.arcobackend.shared.infrastructure.web.exception.ApiErrorResponse;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PayrollExceptionHandler {

    @ExceptionHandler({
            PayrollRunNotFoundException.class,
            PayrollItemNotFoundException.class,
            SalaryAdvanceNotFoundException.class
    })
    public ResponseEntity<ApiErrorResponse> handleNotFound(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                exception.getMessage(),
                null
        ));
    }

    @ExceptionHandler({
            PayrollPeriodOverlapException.class,
            PayrollAlreadyFinalizedException.class,
            PayrollCannotBeFinalizedException.class,
            InvalidSalaryAdvanceStateException.class,
            SalaryAdvanceLockedByPayrollException.class
    })
    public ResponseEntity<ApiErrorResponse> handleConflict(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.CONFLICT.value(),
                exception.getMessage(),
                null
        ));
    }
}
