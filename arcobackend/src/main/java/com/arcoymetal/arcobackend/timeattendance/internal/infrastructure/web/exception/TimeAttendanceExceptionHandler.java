package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.exception;

import java.time.Instant;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.arcoymetal.arcobackend.shared.infrastructure.web.exception.ApiErrorResponse;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentAccessDeniedException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentConflictException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentLockedByPayrollException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentNotFoundException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.DuplicateHolidayDateException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.EmployeeNotActiveOnIncidentDateException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.HolidayInUseException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.HolidayNotFoundException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.InvalidAttendanceIncidentStateException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.InvalidHolidayOrRestDayWorkDateException;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TimeAttendanceExceptionHandler {

    @ExceptionHandler({
            HolidayNotFoundException.class,
            AttendanceIncidentNotFoundException.class
    })
    public ResponseEntity<ApiErrorResponse> handleNotFound(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                exception.getMessage(),
                null
        ));
    }

    @ExceptionHandler(AttendanceIncidentAccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleForbidden(AttendanceIncidentAccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.FORBIDDEN.value(),
                exception.getMessage(),
                null
        ));
    }

    @ExceptionHandler(InvalidHolidayOrRestDayWorkDateException.class)
    public ResponseEntity<ApiErrorResponse> handleBadRequest(InvalidHolidayOrRestDayWorkDateException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                exception.getMessage(),
                null
        ));
    }

    @ExceptionHandler({
            DuplicateHolidayDateException.class,
            HolidayInUseException.class,
            EmployeeNotActiveOnIncidentDateException.class,
            AttendanceIncidentConflictException.class,
            AttendanceIncidentLockedByPayrollException.class,
            InvalidAttendanceIncidentStateException.class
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
