package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.GetAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentNotFoundException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncidentId;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GetAttendanceIncidentService implements GetAttendanceIncidentUseCase {

    private final AttendanceIncidentRepository incidentRepository;
    private final EmployeeEmploymentCoverageProvider employmentCoverageProvider;
    private final TimeAttendanceDetailsMapper detailsMapper;

    @Override
    @Transactional(readOnly = true)
    public AttendanceIncidentDetails getById(UUID incidentId) {
        AttendanceIncident incident = incidentRepository.findById(AttendanceIncidentId.of(incidentId))
                .orElseThrow(() -> new AttendanceIncidentNotFoundException(incidentId));

        Map<UUID, EmployeeBasicInfo> employeeInfo = employmentCoverageProvider.findBasicInfoByIds(
                Set.of(incident.getEmployeeId().value())
        );
        return detailsMapper.toIncidentDetails(incident, employeeInfo);
    }
}
