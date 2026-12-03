package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.timeattendance.internal.application.command.RecordAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.RecordAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendancePayrollLockChecker;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.HolidayRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentLockedByPayrollException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.EmployeeNotActiveOnIncidentDateException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceConflictPolicy;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.EmployeeId;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.TimeRange;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecordAttendanceIncidentService implements RecordAttendanceIncidentUseCase {

    private final AttendanceIncidentRepository incidentRepository;
    private final HolidayRepository holidayRepository;
    private final EmployeeEmploymentCoverageProvider employmentCoverageProvider;
    private final AttendancePayrollLockChecker payrollLockChecker;
    private final TimeAttendanceDetailsMapper detailsMapper;
    private final Clock clock;

    @Override
    @Transactional
    public AttendanceIncidentDetails record(RecordAttendanceIncidentCommand command) {
        if (!employmentCoverageProvider.hasEmploymentCoverageAt(command.employeeId(), command.incidentDate())) {
            throw new EmployeeNotActiveOnIncidentDateException(command.employeeId(), command.incidentDate());
        }

        if (payrollLockChecker.isLockedByClosedPayroll(command.employeeId(), command.incidentDate())) {
            throw new AttendanceIncidentLockedByPayrollException(
                    "No se puede registrar una novedad en la fecha " + command.incidentDate()
                            + " porque pertenece a una planilla finalizada."
            );
        }

        TimeRange timeRange = (command.startTime() != null || command.endTime() != null)
                ? new TimeRange(command.startTime(), command.endTime())
                : null;

        boolean isHoliday = holidayRepository.existsByDate(command.incidentDate());

        AttendanceIncident incident = AttendanceIncident.record(
                EmployeeId.of(command.employeeId()),
                command.incidentDate(),
                command.incidentType(),
                command.unit(),
                command.quantity(),
                timeRange,
                isHoliday,
                command.referenceDocument(),
                command.notes(),
                command.actorUserId(),
                command.actorIsAdmin(),
                clock.instant()
        );

        List<AttendanceIncident> existingOnDate = incidentRepository.findByEmployeeIdAndDate(
                command.employeeId(),
                command.incidentDate()
        );
        AttendanceConflictPolicy.validateNoConflicts(incident, existingOnDate);

        AttendanceIncident saved = incidentRepository.save(incident);
        Map<UUID, EmployeeBasicInfo> employeeInfo = employmentCoverageProvider.findBasicInfoByIds(
                Set.of(saved.getEmployeeId().value())
        );
        return detailsMapper.toIncidentDetails(saved, employeeInfo);
    }
}
