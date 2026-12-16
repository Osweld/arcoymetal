package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.payroll.internal.application.command.CancelSalaryAdvanceCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.CancelSalaryAdvanceUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.SalaryAdvanceRepository;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvance;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.SalaryAdvanceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CancelSalaryAdvanceService implements CancelSalaryAdvanceUseCase {

    private final SalaryAdvanceRepository salaryAdvanceRepository;
    private final EmployeeEmploymentCoverageProvider employeeCoverageProvider;
    private final Clock clock;

    @Override
    @Transactional
    public SalaryAdvanceDetails cancel(CancelSalaryAdvanceCommand command) {
        Objects.requireNonNull(command, "CancelSalaryAdvanceCommand cannot be null");
        Objects.requireNonNull(command.advanceId(), "advanceId cannot be null");
        Objects.requireNonNull(command.cancelledByUserId(), "cancelledByUserId cannot be null");

        SalaryAdvance advance = salaryAdvanceRepository.findById(command.advanceId())
                .orElseThrow(() -> new SalaryAdvanceNotFoundException(command.advanceId()));

        advance.cancel(command.cancelledByUserId(), command.reason(), Instant.now(clock));
        SalaryAdvance saved = salaryAdvanceRepository.save(advance);

        Map<UUID, EmployeeBasicInfo> infoMap = employeeCoverageProvider.findBasicInfoByIds(
                List.of(saved.getEmployeeId())
        );
        return CreateSalaryAdvanceService.toDetails(saved, infoMap.get(saved.getEmployeeId()));
    }
}
