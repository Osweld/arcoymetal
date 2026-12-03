package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.employee.api.EmployeeEmploymentCoverageProvider;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.SearchAttendanceIncidentsUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.query.SearchAttendanceIncidentsQuery;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SearchAttendanceIncidentsService implements SearchAttendanceIncidentsUseCase {

    private final AttendanceIncidentRepository incidentRepository;
    private final EmployeeEmploymentCoverageProvider employmentCoverageProvider;
    private final TimeAttendanceDetailsMapper detailsMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResult<AttendanceIncidentDetails> search(SearchAttendanceIncidentsQuery query) {
        if (query.fromDate() != null && query.toDate() != null && query.fromDate().isAfter(query.toDate())) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final.");
        }

        PageResult<AttendanceIncident> page = incidentRepository.search(query);
        Set<UUID> employeeIds = page.content().stream()
                .map(incident -> incident.getEmployeeId().value())
                .collect(Collectors.toSet());

        Map<UUID, EmployeeBasicInfo> employeeInfo = employmentCoverageProvider.findBasicInfoByIds(employeeIds);
        List<AttendanceIncidentDetails> content = page.content().stream()
                .map(incident -> detailsMapper.toIncidentDetails(incident, employeeInfo))
                .toList();

        return new PageResult<>(
                content,
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }
}
