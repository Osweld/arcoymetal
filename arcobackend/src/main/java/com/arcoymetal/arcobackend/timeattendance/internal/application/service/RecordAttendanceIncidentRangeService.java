package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.timeattendance.internal.application.command.RecordAttendanceIncidentRangeCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.RecordAttendanceIncidentRangeUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendancePayrollLockChecker;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.HolidayRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentLockedByPayrollException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.EmployeeNotActiveOnIncidentDateException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceConflictPolicy;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.EmployeeId;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentDateRange;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentUnit;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecordAttendanceIncidentRangeService implements RecordAttendanceIncidentRangeUseCase {

    private static final BigDecimal ONE_DAY = new BigDecimal("1.00");

    private final AttendanceIncidentRepository incidentRepository;
    private final HolidayRepository holidayRepository;
    private final EmployeeEmploymentCoverageProvider employmentCoverageProvider;
    private final AttendancePayrollLockChecker payrollLockChecker;
    private final TimeAttendanceDetailsMapper detailsMapper;
    private final Clock clock;

    @Override
    @Transactional
    public List<AttendanceIncidentDetails> recordRange(RecordAttendanceIncidentRangeCommand command) {
        IncidentDateRange.validateSupportsDateRange(command.incidentType());
        IncidentDateRange dateRange = new IncidentDateRange(command.startDate(), command.endDate());

        Instant recordedAt = clock.instant();
        List<AttendanceIncident> savedIncidents = new ArrayList<>();

        for (LocalDate date : dateRange.dates()) {
            if (!employmentCoverageProvider.hasEmploymentCoverageAt(command.employeeId(), date)) {
                throw new EmployeeNotActiveOnIncidentDateException(command.employeeId(), date);
            }

            if (payrollLockChecker.isLockedByClosedPayroll(command.employeeId(), date)) {
                throw new AttendanceIncidentLockedByPayrollException(
                        "No se puede registrar una novedad en la fecha " + date
                                + " porque pertenece a una planilla finalizada."
                );
            }

            boolean isHoliday = holidayRepository.existsByDate(date);

            AttendanceIncident incident = AttendanceIncident.record(
                    EmployeeId.of(command.employeeId()),
                    date,
                    command.incidentType(),
                    IncidentUnit.DAYS,
                    ONE_DAY,
                    null,
                    isHoliday,
                    command.referenceDocument(),
                    command.notes(),
                    command.actorUserId(),
                    command.actorIsAdmin(),
                    recordedAt
            );

            List<AttendanceIncident> existingOnDate = incidentRepository.findByEmployeeIdAndDate(
                    command.employeeId(),
                    date
            );
            AttendanceConflictPolicy.validateNoConflicts(incident, existingOnDate);

            savedIncidents.add(incidentRepository.save(incident));
        }

        Map<UUID, EmployeeBasicInfo> employeeInfo = employmentCoverageProvider.findBasicInfoByIds(
                Set.of(command.employeeId())
        );

        return savedIncidents.stream()
                .map(saved -> detailsMapper.toIncidentDetails(saved, employeeInfo))
                .toList();
    }
}
