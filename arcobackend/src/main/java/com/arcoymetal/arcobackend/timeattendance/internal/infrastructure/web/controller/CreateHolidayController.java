package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.CreateHolidayCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.CreateHolidayUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request.CreateHolidayRequest;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.HolidayResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/holidays")
@RequiredArgsConstructor
public class CreateHolidayController {

    private final CreateHolidayUseCase createHolidayUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @PostMapping
    public ResponseEntity<HolidayResponse> create(@Valid @RequestBody CreateHolidayRequest request) {
        var details = createHolidayUseCase.create(new CreateHolidayCommand(
                request.holidayDate(),
                request.name(),
                request.description()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(webMapper.toHolidayResponse(details));
    }
}
