package com.arcoymetal.arcobackend.employee.internal.infrastructure.api;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.ActiveEmployeeCompensationProvider;
import com.arcoymetal.arcobackend.employee.api.EmployeeCompensationSnapshot;
import com.arcoymetal.arcobackend.employee.api.EmployeePeriodCompensationSnapshot;
import com.arcoymetal.arcobackend.employee.api.PayrollCompensationTranche;
import com.arcoymetal.arcobackend.employee.internal.domain.employment.EmploymentStatus;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.entity.EmployeeEntity;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.entity.EmploymentChangeEntity;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.entity.EmploymentPeriodEntity;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.repository.SpringDataEmployeeRepository;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.repository.SpringDataEmploymentChangeRepository;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.repository.SpringDataEmploymentPeriodRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ActiveEmployeeCompensationProviderImpl implements ActiveEmployeeCompensationProvider {

    private final SpringDataEmployeeRepository employeeRepository;
    private final SpringDataEmploymentPeriodRepository employmentPeriodRepository;
    private final SpringDataEmploymentChangeRepository employmentChangeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeCompensationSnapshot> findActiveCompensationsAt(LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "referenceDate cannot be null");

        List<EmploymentPeriodEntity> activePeriods = employmentPeriodRepository
                .findByStatusAndStartDateLessThanEqual(EmploymentStatus.ACTIVE, referenceDate);

        if (activePeriods.isEmpty()) {
            return List.of();
        }

        List<UUID> employeeIds = activePeriods.stream()
                .map(EmploymentPeriodEntity::getEmployeeId)
                .toList();
        Map<UUID, EmployeeEntity> employeesById = employeeRepository.findAllById(employeeIds).stream()
                .collect(Collectors.toMap(EmployeeEntity::getId, Function.identity()));

        return activePeriods.stream()
                .map(period -> resolveSnapshot(employeesById.get(period.getEmployeeId()), period, referenceDate))
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmployeeCompensationSnapshot> findCompensationAt(UUID employeeId, LocalDate referenceDate) {
        Objects.requireNonNull(employeeId, "employeeId cannot be null");
        Objects.requireNonNull(referenceDate, "referenceDate cannot be null");

        return employmentPeriodRepository
                .findByEmployeeIdAndStatusAndStartDateLessThanEqual(employeeId, EmploymentStatus.ACTIVE, referenceDate)
                .flatMap(period -> employeeRepository.findById(employeeId)
                        .flatMap(employee -> resolveSnapshot(employee, period, referenceDate)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeePeriodCompensationSnapshot> findCompensationsCoveringRange(
            LocalDate periodStart,
            LocalDate periodEnd
    ) {
        Objects.requireNonNull(periodStart, "periodStart cannot be null");
        Objects.requireNonNull(periodEnd, "periodEnd cannot be null");
        if (periodStart.isAfter(periodEnd)) {
            throw new IllegalArgumentException("periodStart cannot be after periodEnd");
        }

        List<EmploymentPeriodEntity> coveringPeriods = employmentPeriodRepository
                .findAllCoveringRange(periodStart, periodEnd);
        if (coveringPeriods.isEmpty()) {
            return List.of();
        }

        List<UUID> employeeIds = coveringPeriods.stream()
                .map(EmploymentPeriodEntity::getEmployeeId)
                .distinct()
                .toList();
        Map<UUID, EmployeeEntity> employeesById = employeeRepository.findAllById(employeeIds).stream()
                .collect(Collectors.toMap(EmployeeEntity::getId, Function.identity()));

        List<UUID> employmentIds = coveringPeriods.stream()
                .map(EmploymentPeriodEntity::getEmploymentId)
                .toList();
        Map<UUID, List<EmploymentChangeEntity>> changesByEmploymentId = employmentChangeRepository
                .findByEmploymentIdInOrderByEffectiveFromDesc(employmentIds)
                .stream()
                .collect(Collectors.groupingBy(EmploymentChangeEntity::getEmploymentId));

        Map<UUID, List<EmploymentPeriodEntity>> periodsByEmployee = coveringPeriods.stream()
                .collect(Collectors.groupingBy(
                        EmploymentPeriodEntity::getEmployeeId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<EmployeePeriodCompensationSnapshot> results = new ArrayList<>();
        for (Map.Entry<UUID, List<EmploymentPeriodEntity>> entry : periodsByEmployee.entrySet()) {
            EmployeeEntity employee = employeesById.get(entry.getKey());
            if (employee == null) {
                continue;
            }

            List<PayrollCompensationTranche> tranches = new ArrayList<>();
            List<EmploymentPeriodEntity> sortedPeriods = entry.getValue().stream()
                    .sorted(Comparator.comparing(EmploymentPeriodEntity::getStartDate))
                    .toList();

            for (EmploymentPeriodEntity period : sortedPeriods) {
                List<EmploymentChangeEntity> periodChanges = changesByEmploymentId
                        .getOrDefault(period.getEmploymentId(), List.of());
                tranches.addAll(slicePeriodIntoTranches(period, periodChanges, periodStart, periodEnd));
            }

            if (!tranches.isEmpty()) {
                results.add(new EmployeePeriodCompensationSnapshot(
                        employee.getId(),
                        employee.getFirstName() + " " + employee.getLastName(),
                        employee.getDui(),
                        employee.getNit(),
                        employee.getIsss(),
                        employee.getNup(),
                        employee.getPensionFundInstitution().name(),
                        List.copyOf(tranches)
                ));
            }
        }

        results.sort(Comparator.comparing(
                EmployeePeriodCompensationSnapshot::fullName,
                String.CASE_INSENSITIVE_ORDER
        ));
        return List.copyOf(results);
    }

    private List<PayrollCompensationTranche> slicePeriodIntoTranches(
            EmploymentPeriodEntity period,
            List<EmploymentChangeEntity> rawChanges,
            LocalDate periodStart,
            LocalDate periodEnd
    ) {
        LocalDate effectivePeriodStart = period.getStartDate().isAfter(periodStart)
                ? period.getStartDate()
                : periodStart;
        LocalDate effectivePeriodEnd = (period.getEndDate() != null && period.getEndDate().isBefore(periodEnd))
                ? period.getEndDate()
                : periodEnd;

        if (effectivePeriodStart.isAfter(effectivePeriodEnd)) {
            return List.of();
        }

        List<EmploymentChangeEntity> eligibleChanges = rawChanges.stream()
                .filter(change -> !change.getEffectiveFrom().isAfter(effectivePeriodEnd))
                .sorted(Comparator.comparing(EmploymentChangeEntity::getEffectiveFrom))
                .toList();
        if (eligibleChanges.isEmpty()) {
            return List.of();
        }

        EmploymentChangeEntity baseline = null;
        List<EmploymentChangeEntity> inRangeChanges = new ArrayList<>();
        for (EmploymentChangeEntity change : eligibleChanges) {
            if (!change.getEffectiveFrom().isAfter(effectivePeriodStart)) {
                baseline = change;
            } else {
                inRangeChanges.add(change);
            }
        }

        List<EmploymentChangeEntity> activeSequence = new ArrayList<>();
        if (baseline != null) {
            activeSequence.add(baseline);
        }
        activeSequence.addAll(inRangeChanges);

        List<PayrollCompensationTranche> tranches = new ArrayList<>();
        for (int i = 0; i < activeSequence.size(); i++) {
            EmploymentChangeEntity current = activeSequence.get(i);
            LocalDate trancheStart = current.getEffectiveFrom().isAfter(effectivePeriodStart)
                    ? current.getEffectiveFrom()
                    : effectivePeriodStart;
            LocalDate trancheEnd = (i + 1 < activeSequence.size())
                    ? activeSequence.get(i + 1).getEffectiveFrom().minusDays(1)
                    : effectivePeriodEnd;
            if (trancheEnd.isAfter(effectivePeriodEnd)) {
                trancheEnd = effectivePeriodEnd;
            }
            if (!trancheStart.isAfter(trancheEnd)) {
                int coveredDays = (int) ChronoUnit.DAYS.between(trancheStart, trancheEnd) + 1;
                tranches.add(new PayrollCompensationTranche(
                        period.getEmploymentId(),
                        trancheStart,
                        trancheEnd,
                        coveredDays,
                        current.getJobTitle(),
                        current.getContractType().name(),
                        current.getBaseSalary(),
                        current.getEffectiveFrom()
                ));
            }
        }

        return tranches;
    }

    private Optional<EmployeeCompensationSnapshot> resolveSnapshot(
            EmployeeEntity employee,
            EmploymentPeriodEntity period,
            LocalDate referenceDate
    ) {
        if (employee == null) {
            return Optional.empty();
        }
        return employmentChangeRepository
                .findFirstByEmploymentIdAndEffectiveFromLessThanEqualOrderByEffectiveFromDesc(
                        period.getEmploymentId(),
                        referenceDate
                )
                .map(change -> toSnapshot(employee, period, change));
    }

    private EmployeeCompensationSnapshot toSnapshot(
            EmployeeEntity employee,
            EmploymentPeriodEntity period,
            EmploymentChangeEntity change
    ) {
        return new EmployeeCompensationSnapshot(
                employee.getId(),
                employee.getFirstName() + " " + employee.getLastName(),
                employee.getDui(),
                employee.getNit(),
                employee.getIsss(),
                employee.getNup(),
                employee.getPensionFundInstitution().name(),
                period.getEmploymentId(),
                period.getStartDate(),
                change.getJobTitle(),
                change.getContractType().name(),
                change.getBaseSalary(),
                change.getEffectiveFrom()
        );
    }
}
