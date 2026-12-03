package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.time.Clock;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.timeattendance.internal.application.command.ApproveAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.ApproveAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendancePayrollLockChecker;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentLockedByPayrollException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentNotFoundException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncidentId;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApproveAttendanceIncidentService implements ApproveAttendanceIncidentUseCase {

    private final AttendanceIncidentRepository incidentRepository;
    private final EmployeeEmploymentCoverageProvider employmentCoverageProvider;
    private final AttendancePayrollLockChecker payrollLockChecker;
    private final TimeAttendanceDetailsMapper detailsMapper;
    private final Clock clock;

    @Override
    @Transactional
    public AttendanceIncidentDetails approve(ApproveAttendanceIncidentCommand command) {
        AttendanceIncident incident = incidentRepository.findById(AttendanceIncidentId.of(command.incidentId()))
                .orElseThrow(() -> new AttendanceIncidentNotFoundException(command.incidentId()));

        UUID employeeId = incident.getEmployeeId().value();
        if (payrollLockChecker.isLockedByClosedPayroll(employeeId, incident.getIncidentDate())) {
            throw new AttendanceIncidentLockedByPayrollException(
                    "No se puede aprobar la novedad porque corresponde a una planilla finalizada."
            );
        }

        incident.approve(command.actorUserId(), clock.instant());
        AttendanceIncident saved = incidentRepository.save(incident);
        Map<UUID, EmployeeBasicInfo> employeeInfo = employmentCoverageProvider.findBasicInfoByIds(Set.of(employeeId));
        return detailsMapper.toIncidentDetails(saved, employeeInfo);
    }
}
