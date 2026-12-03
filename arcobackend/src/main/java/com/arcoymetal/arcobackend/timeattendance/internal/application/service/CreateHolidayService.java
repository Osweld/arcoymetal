package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.CreateHolidayCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.HolidayDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.CreateHolidayUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.HolidayRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.DuplicateHolidayDateException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.Holiday;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CreateHolidayService implements CreateHolidayUseCase {

    private final HolidayRepository holidayRepository;
    private final TimeAttendanceDetailsMapper detailsMapper;

    @Override
    @Transactional
    public HolidayDetails create(CreateHolidayCommand command) {
        if (command.holidayDate() != null && holidayRepository.existsByDate(command.holidayDate())) {
            throw new DuplicateHolidayDateException(command.holidayDate());
        }
        Holiday holiday = Holiday.create(command.holidayDate(), command.name(), command.description());
        Holiday saved = holidayRepository.save(holiday);
        return detailsMapper.toHolidayDetails(saved);
    }
}
