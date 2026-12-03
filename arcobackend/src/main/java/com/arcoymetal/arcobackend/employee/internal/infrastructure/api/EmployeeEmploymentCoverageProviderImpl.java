package com.arcoymetal.arcobackend.employee.internal.infrastructure.api;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.repository.SpringDataEmployeeRepository;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.repository.SpringDataEmploymentPeriodRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EmployeeEmploymentCoverageProviderImpl implements EmployeeEmploymentCoverageProvider {

    private final SpringDataEmploymentPeriodRepository employmentPeriodRepository;
    private final SpringDataEmployeeRepository employeeRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean hasEmploymentCoverageAt(UUID employeeId, LocalDate date) {
        Objects.requireNonNull(employeeId, "employeeId cannot be null");
        Objects.requireNonNull(date, "date cannot be null");
        return employmentPeriodRepository.existsCoveringPeriodAt(employeeId, date);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, EmployeeBasicInfo> findBasicInfoByIds(Collection<UUID> employeeIds) {
        if (employeeIds == null || employeeIds.isEmpty()) {
            return Map.of();
        }
        return employeeRepository.findAllById(employeeIds).stream()
                .map(employee -> new EmployeeBasicInfo(
                        employee.getId(),
                        employee.getFirstName() + " " + employee.getLastName(),
                        employee.getDui()
                ))
                .collect(Collectors.toMap(EmployeeBasicInfo::employeeId, Function.identity()));
    }
}
