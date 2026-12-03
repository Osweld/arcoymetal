package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.timeattendance.internal.application.command.UpdateAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.UpdateAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendancePayrollLockChecker;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.HolidayRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentLockedByPayrollException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentNotFoundException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.EmployeeNotActiveOnIncidentDateException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceConflictPolicy;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncidentId;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.TimeRange;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UpdateAttendanceIncidentService implements UpdateAttendanceIncidentUseCase {

    private final AttendanceIncidentRepository incidentRepository;
    private final HolidayRepository holidayRepository;
    private final EmployeeEmploymentCoverageProvider employmentCoverageProvider;
    private final AttendancePayrollLockChecker payrollLockChecker;
    private final TimeAttendanceDetailsMapper detailsMapper;

    @Override
    @Transactional
    public AttendanceIncidentDetails update(UpdateAttendanceIncidentCommand command) {
        AttendanceIncident incident = incidentRepository.findById(AttendanceIncidentId.of(command.incidentId()))
                .orElseThrow(() -> new AttendanceIncidentNotFoundException(command.incidentId()));

        UUID employeeId = incident.getEmployeeId().value();
        LocalDate originalDate = incident.getIncidentDate();

        if (payrollLockChecker.isLockedByClosedPayroll(employeeId, originalDate)
                || payrollLockChecker.isLockedByClosedPayroll(employeeId, command.incidentDate())) {
            throw new AttendanceIncidentLockedByPayrollException(
                    "No se puede editar la novedad porque está bloqueada por una planilla finalizada."
            );
        }

        if (!employmentCoverageProvider.hasEmploymentCoverageAt(employeeId, command.incidentDate())) {
            throw new EmployeeNotActiveOnIncidentDateException(employeeId, command.incidentDate());
        }

        TimeRange timeRange = (command.startTime() != null || command.endTime() != null)
                ? new TimeRange(command.startTime(), command.endTime())
                : null;
        boolean isHoliday = holidayRepository.existsByDate(command.incidentDate());

        incident.update(
                command.incidentDate(),
                command.incidentType(),
                command.unit(),
                command.quantity(),
                timeRange,
                isHoliday,
                command.referenceDocument(),
                command.notes(),
                command.actorUserId(),
                command.actorIsAdmin()
        );

        List<AttendanceIncident> existingOnDate = incidentRepository.findByEmployeeIdAndDate(
                employeeId,
                command.incidentDate()
        );
        AttendanceConflictPolicy.validateNoConflicts(incident, existingOnDate);

        AttendanceIncident saved = incidentRepository.save(incident);
        Map<UUID, EmployeeBasicInfo> employeeInfo = employmentCoverageProvider.findBasicInfoByIds(Set.of(employeeId));
        return detailsMapper.toIncidentDetails(saved, employeeInfo);
    }
}
