package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.DeleteHolidayCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.DeleteHolidayUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.HolidayRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.HolidayInUseException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.HolidayNotFoundException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.Holiday;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.HolidayId;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeleteHolidayService implements DeleteHolidayUseCase {

    private final HolidayRepository holidayRepository;
    private final AttendanceIncidentRepository incidentRepository;

    @Override
    @Transactional
    public void delete(DeleteHolidayCommand command) {
        HolidayId id = HolidayId.of(command.holidayId());
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new HolidayNotFoundException(command.holidayId()));

        if (incidentRepository.existsApprovedOnDate(holiday.getHolidayDate())) {
            throw new HolidayInUseException(holiday.getHolidayDate());
        }

        holidayRepository.deleteById(id);
    }
}
