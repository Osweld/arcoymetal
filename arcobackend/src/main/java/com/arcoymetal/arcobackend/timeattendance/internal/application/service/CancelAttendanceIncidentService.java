package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.timeattendance.internal.application.command.CancelAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.CancelAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendancePayrollLockChecker;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentLockedByPayrollException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentNotFoundException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncidentId;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CancelAttendanceIncidentService implements CancelAttendanceIncidentUseCase {

    private final AttendanceIncidentRepository incidentRepository;
    private final EmployeeEmploymentCoverageProvider employmentCoverageProvider;
    private final AttendancePayrollLockChecker payrollLockChecker;
    private final TimeAttendanceDetailsMapper detailsMapper;

    @Override
    @Transactional
    public AttendanceIncidentDetails cancel(CancelAttendanceIncidentCommand command) {
        AttendanceIncident incident = incidentRepository.findById(AttendanceIncidentId.of(command.incidentId()))
                .orElseThrow(() -> new AttendanceIncidentNotFoundException(command.incidentId()));

        UUID employeeId = incident.getEmployeeId().value();
        if (payrollLockChecker.isLockedByClosedPayroll(employeeId, incident.getIncidentDate())) {
            throw new AttendanceIncidentLockedByPayrollException(
                    "No se puede anular la novedad porque está bloqueada por una planilla finalizada."
            );
        }

        incident.cancel(command.actorUserId(), command.actorIsAdmin(), command.cancellationReason());
        AttendanceIncident saved = incidentRepository.save(incident);
        Map<UUID, EmployeeBasicInfo> employeeInfo = employmentCoverageProvider.findBasicInfoByIds(Set.of(employeeId));
        return detailsMapper.toIncidentDetails(saved, employeeInfo);
    }
}
