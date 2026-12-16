package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.ListSalaryAdvancesUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.SalaryAdvanceRepository;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListSalaryAdvancesQuery;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvance;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListSalaryAdvancesService implements ListSalaryAdvancesUseCase {

    private final SalaryAdvanceRepository salaryAdvanceRepository;
    private final EmployeeEmploymentCoverageProvider employeeCoverageProvider;

    @Override
    @Transactional(readOnly = true)
    public PageResult<SalaryAdvanceDetails> list(ListSalaryAdvancesQuery query) {
        Objects.requireNonNull(query, "ListSalaryAdvancesQuery cannot be null");

        PageResult<SalaryAdvance> page = salaryAdvanceRepository.search(query);
        if (page.content().isEmpty()) {
            return new PageResult<>(
                    List.of(), page.page(), page.size(),
                    page.totalElements(), page.totalPages(), page.hasNext(), page.hasPrevious()
            );
        }

        List<UUID> employeeIds = page.content().stream()
                .map(SalaryAdvance::getEmployeeId)
                .distinct()
                .toList();
        Map<UUID, EmployeeBasicInfo> infoMap = employeeCoverageProvider.findBasicInfoByIds(employeeIds);

        List<SalaryAdvanceDetails> details = page.content().stream()
                .map(adv -> CreateSalaryAdvanceService.toDetails(adv, infoMap.get(adv.getEmployeeId())))
                .toList();

        return new PageResult<>(
                details, page.page(), page.size(),
                page.totalElements(), page.totalPages(), page.hasNext(), page.hasPrevious()
        );
    }
}
