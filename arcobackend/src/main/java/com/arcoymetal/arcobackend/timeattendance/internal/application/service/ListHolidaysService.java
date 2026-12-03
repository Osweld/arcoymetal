package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.HolidayDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.ListHolidaysUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.HolidayRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.query.ListHolidaysQuery;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.Holiday;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListHolidaysService implements ListHolidaysUseCase {

    private final HolidayRepository holidayRepository;
    private final TimeAttendanceDetailsMapper detailsMapper;

    @Override
    @Transactional(readOnly = true)
    public List<HolidayDetails> list(ListHolidaysQuery query) {
        List<Holiday> holidays;
        if (query.fromDate() != null && query.toDate() != null) {
            if (query.fromDate().isAfter(query.toDate())) {
                throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final.");
            }
            holidays = holidayRepository.findByDateRange(query.fromDate(), query.toDate());
        } else if (query.year() != null) {
            LocalDate start = LocalDate.of(query.year(), 1, 1);
            LocalDate end = LocalDate.of(query.year(), 12, 31);
            holidays = holidayRepository.findByDateRange(start, end);
        } else {
            holidays = holidayRepository.findAllOrdered();
        }

        return holidays.stream()
                .map(detailsMapper::toHolidayDetails)
                .toList();
    }
}
