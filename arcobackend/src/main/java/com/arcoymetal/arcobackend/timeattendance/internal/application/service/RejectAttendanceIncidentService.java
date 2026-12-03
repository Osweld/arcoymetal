package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.time.Clock;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.timeattendance.internal.application.command.RejectAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.RejectAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentNotFoundException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncidentId;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RejectAttendanceIncidentService implements RejectAttendanceIncidentUseCase {

    private final AttendanceIncidentRepository incidentRepository;
    private final EmployeeEmploymentCoverageProvider employmentCoverageProvider;
    private final TimeAttendanceDetailsMapper detailsMapper;
    private final Clock clock;

    @Override
    @Transactional
    public AttendanceIncidentDetails reject(RejectAttendanceIncidentCommand command) {
        AttendanceIncident incident = incidentRepository.findById(AttendanceIncidentId.of(command.incidentId()))
                .orElseThrow(() -> new AttendanceIncidentNotFoundException(command.incidentId()));

        incident.reject(command.actorUserId(), command.rejectionReason(), clock.instant());
        AttendanceIncident saved = incidentRepository.save(incident);
        Map<UUID, EmployeeBasicInfo> employeeInfo = employmentCoverageProvider.findBasicInfoByIds(
                Set.of(saved.getEmployeeId().value())
        );
        return detailsMapper.toIncidentDetails(saved, employeeInfo);
    }
}
