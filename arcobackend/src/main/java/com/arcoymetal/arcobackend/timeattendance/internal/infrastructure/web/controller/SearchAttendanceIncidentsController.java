package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.SearchAttendanceIncidentsUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.query.SearchAttendanceIncidentsQuery;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentStatus;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentType;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentPageResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/attendance-incidents")
@RequiredArgsConstructor
public class SearchAttendanceIncidentsController {

    private final SearchAttendanceIncidentsUseCase searchAttendanceIncidentsUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @GetMapping
    public ResponseEntity<AttendanceIncidentPageResponse> search(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) IncidentType type,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var result = searchAttendanceIncidentsUseCase.search(new SearchAttendanceIncidentsQuery(
                employeeId, fromDate, toDate, type, status, page, size
        ));
        return ResponseEntity.ok(webMapper.toIncidentPageResponse(result));
    }
}
