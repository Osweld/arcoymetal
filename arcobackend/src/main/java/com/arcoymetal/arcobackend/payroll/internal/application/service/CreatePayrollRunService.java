package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.payroll.internal.application.command.CreatePayrollRunCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.CreatePayrollRunUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunRepository;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollPeriodOverlapException;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollRun;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CreatePayrollRunService implements CreatePayrollRunUseCase {

    private final PayrollRunRepository payrollRunRepository;
    private final PayrollCalculationAssembler calculationAssembler;
    private final Clock clock;

    @Override
    @Transactional
    public PayrollRunDetails create(CreatePayrollRunCommand command) {
        Objects.requireNonNull(command, "CreatePayrollRunCommand cannot be null");
        Objects.requireNonNull(command.periodStart(), "periodStart cannot be null");
        Objects.requireNonNull(command.periodEnd(), "periodEnd cannot be null");
        if (command.periodStart().isAfter(command.periodEnd())) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }

        if (payrollRunRepository.existsOverlappingRange(command.periodStart(), command.periodEnd())) {
            throw new PayrollPeriodOverlapException(command.periodStart(), command.periodEnd());
        }

        Instant now = Instant.now(clock);
        List<PayrollItem> calculatedItems = calculationAssembler.calculateAllForPeriod(
                command.periodStart(),
                command.periodEnd(),
                command.frequency()
        );

        PayrollRun payrollRun = PayrollRun.createDraft(
                command.periodStart(),
                command.periodEnd(),
                command.frequency(),
                command.description(),
                calculatedItems,
                now
        );

        PayrollRun saved = payrollRunRepository.save(payrollRun);
        return calculationAssembler.toDetails(saved);
    }
}
