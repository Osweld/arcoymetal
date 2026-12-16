package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.payroll.internal.application.command.RecalculatePayrollRunCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.RecalculatePayrollRunUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunRepository;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollAlreadyFinalizedException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollRunNotFoundException;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollRun;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecalculatePayrollRunService implements RecalculatePayrollRunUseCase {

    private final PayrollRunRepository payrollRunRepository;
    private final PayrollCalculationAssembler calculationAssembler;
    private final Clock clock;

    @Override
    @Transactional
    public PayrollRunDetails recalculate(RecalculatePayrollRunCommand command) {
        Objects.requireNonNull(command, "RecalculatePayrollRunCommand cannot be null");
        Objects.requireNonNull(command.payrollRunId(), "payrollRunId cannot be null");

        PayrollRun payrollRun = payrollRunRepository.findById(command.payrollRunId())
                .orElseThrow(() -> new PayrollRunNotFoundException(command.payrollRunId()));

        if (payrollRun.isFinalized()) {
            throw new PayrollAlreadyFinalizedException(command.payrollRunId());
        }

        List<PayrollItem> recalculatedItems = calculationAssembler.calculateAllForPeriod(
                payrollRun.getPeriodStart(),
                payrollRun.getPeriodEnd(),
                payrollRun.getFrequency()
        );

        payrollRun.replaceCalculatedItems(recalculatedItems, Instant.now(clock));
        PayrollRun saved = payrollRunRepository.save(payrollRun);
        return calculationAssembler.toDetails(saved);
    }
}
