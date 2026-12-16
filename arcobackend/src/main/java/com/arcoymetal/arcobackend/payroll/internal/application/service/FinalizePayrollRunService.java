package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.payroll.api.PayrollFinalizedEvent;
import com.arcoymetal.arcobackend.payroll.internal.application.command.FinalizePayrollRunCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.FinalizePayrollRunUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunRepository;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.SalaryAdvanceRepository;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvance;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollAlreadyFinalizedException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollRunNotFoundException;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollRun;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FinalizePayrollRunService implements FinalizePayrollRunUseCase {

    private final PayrollRunRepository payrollRunRepository;
    private final SalaryAdvanceRepository salaryAdvanceRepository;
    private final PayrollCalculationAssembler calculationAssembler;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    @Override
    @Transactional
    public PayrollRunDetails finalizeRun(FinalizePayrollRunCommand command) {
        Objects.requireNonNull(command, "FinalizePayrollRunCommand cannot be null");
        Objects.requireNonNull(command.payrollRunId(), "payrollRunId cannot be null");
        Objects.requireNonNull(command.finalizedByUserId(), "finalizedByUserId cannot be null");

        PayrollRun payrollRun = payrollRunRepository.findById(command.payrollRunId())
                .orElseThrow(() -> new PayrollRunNotFoundException(command.payrollRunId()));

        if (payrollRun.isFinalized()) {
            throw new PayrollAlreadyFinalizedException(command.payrollRunId());
        }

        Instant now = Instant.now(clock);
        PayrollCalculationAssembler.PeriodCalculationBatch batch = calculationAssembler.calculateBatchForPeriod(
                payrollRun.getPeriodStart(),
                payrollRun.getPeriodEnd(),
                payrollRun.getFrequency()
        );
        payrollRun.replaceCalculatedItems(batch.items(), now);
        payrollRun.finalizeRun(command.finalizedByUserId(), now);

        PayrollRun saved = payrollRunRepository.save(payrollRun);

        List<SalaryAdvance> advancesToMarkApplied = new ArrayList<>();
        for (SalaryAdvance advance : batch.candidateAdvances()) {
            BigDecimal appliedAmount = batch.appliedAdvanceAmounts().get(advance.getId().value());
            if (appliedAmount != null && appliedAmount.compareTo(BigDecimal.ZERO) > 0) {
                advance.markApplied(saved.getId().value(), appliedAmount, now);
                advancesToMarkApplied.add(advance);
            }
        }
        if (!advancesToMarkApplied.isEmpty()) {
            salaryAdvanceRepository.saveAll(advancesToMarkApplied);
        }

        eventPublisher.publishEvent(new PayrollFinalizedEvent(
                saved.getId().value(),
                saved.getPeriodStart(),
                saved.getPeriodEnd(),
                saved.getFinalizedAt()
        ));

        return calculationAssembler.toDetails(saved);
    }
}
