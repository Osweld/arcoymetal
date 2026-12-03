package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.ListHolidaysUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.query.ListHolidaysQuery;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.HolidayResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/holidays")
@RequiredArgsConstructor
public class ListHolidaysController {

    private final ListHolidaysUseCase listHolidaysUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @GetMapping
    public ResponseEntity<List<HolidayResponse>> list(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        List<HolidayResponse> response = listHolidaysUseCase.list(new ListHolidaysQuery(year, fromDate, toDate))
                .stream()
                .map(webMapper::toHolidayResponse)
                .toList();
        return ResponseEntity.ok(response);
    }
}
