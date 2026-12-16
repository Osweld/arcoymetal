package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.payroll.internal.application.command.CreateSalaryAdvanceCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.CreateSalaryAdvanceUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunRepository;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.SalaryAdvanceRepository;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvance;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.SalaryAdvanceLockedByPayrollException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CreateSalaryAdvanceService implements CreateSalaryAdvanceUseCase {

    private final SalaryAdvanceRepository salaryAdvanceRepository;
    private final PayrollRunRepository payrollRunRepository;
    private final EmployeeEmploymentCoverageProvider employeeCoverageProvider;

    @Override
    @Transactional
    public SalaryAdvanceDetails create(CreateSalaryAdvanceCommand command) {
        Objects.requireNonNull(command, "CreateSalaryAdvanceCommand cannot be null");
        Objects.requireNonNull(command.employeeId(), "employeeId cannot be null");
        Objects.requireNonNull(command.advanceDate(), "advanceDate cannot be null");

        if (!employeeCoverageProvider.hasEmploymentCoverageAt(command.employeeId(), command.advanceDate())) {
            throw new IllegalArgumentException(
                    "El empleado no cuenta con cobertura laboral vigente en la fecha del adelanto ("
                            + command.advanceDate() + ")."
            );
        }

        if (payrollRunRepository.existsFinalizedCoveringEmployeeDate(command.employeeId(), command.advanceDate())) {
            throw new SalaryAdvanceLockedByPayrollException(command.advanceDate());
        }

        SalaryAdvance advance = SalaryAdvance.create(
                command.employeeId(),
                command.advanceDate(),
                command.amount(),
                command.notes()
        );
        SalaryAdvance saved = salaryAdvanceRepository.save(advance);

        Map<UUID, EmployeeBasicInfo> infoMap = employeeCoverageProvider.findBasicInfoByIds(
                List.of(saved.getEmployeeId())
        );
        EmployeeBasicInfo info = infoMap.get(saved.getEmployeeId());

        return toDetails(saved, info);
    }

    static SalaryAdvanceDetails toDetails(SalaryAdvance advance, EmployeeBasicInfo info) {
        return new SalaryAdvanceDetails(
                advance.getId().value(),
                advance.getEmployeeId(),
                info != null ? info.fullName() : "Empleado",
                info != null ? info.dui() : null,
                advance.getAdvanceDate(),
                advance.getAmount(),
                advance.getNotes(),
                advance.getStatus(),
                advance.getAppliedPayrollRunId(),
                advance.getAppliedAmount(),
                advance.getAppliedAt(),
                advance.getCancelledAt(),
                advance.getCancelledBy(),
                advance.getCancellationReason()
        );
    }
}
