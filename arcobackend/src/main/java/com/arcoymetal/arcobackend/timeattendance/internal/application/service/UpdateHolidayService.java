package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.UpdateHolidayCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.HolidayDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.UpdateHolidayUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.HolidayRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.DuplicateHolidayDateException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.HolidayInUseException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.HolidayNotFoundException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.Holiday;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.HolidayId;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UpdateHolidayService implements UpdateHolidayUseCase {

    private final HolidayRepository holidayRepository;
    private final AttendanceIncidentRepository incidentRepository;
    private final TimeAttendanceDetailsMapper detailsMapper;

    @Override
    @Transactional
    public HolidayDetails update(UpdateHolidayCommand command) {
        HolidayId id = HolidayId.of(command.holidayId());
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new HolidayNotFoundException(command.holidayId()));

        LocalDate previousDate = holiday.getHolidayDate();
        boolean dateChanged = command.holidayDate() != null && !previousDate.equals(command.holidayDate());

        if (dateChanged) {
            if (incidentRepository.existsApprovedOnDate(previousDate)) {
                throw new HolidayInUseException(previousDate);
            }
            if (holidayRepository.existsByDateAndIdNot(command.holidayDate(), id)) {
                throw new DuplicateHolidayDateException(command.holidayDate());
            }
        }

        holiday.update(command.holidayDate(), command.name(), command.description());
        Holiday saved = holidayRepository.save(holiday);
        return detailsMapper.toHolidayDetails(saved);
    }
}
