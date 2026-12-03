package com.arcoymetal.arcobackend.timeattendance.internal.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.Holiday;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.HolidayId;

public interface HolidayRepository {

    Holiday save(Holiday holiday);

    Optional<Holiday> findById(HolidayId id);

    boolean existsByDate(LocalDate holidayDate);

    boolean existsByDateAndIdNot(LocalDate holidayDate, HolidayId excludedId);

    List<Holiday> findAllOrdered();

    List<Holiday> findByDateRange(LocalDate fromDate, LocalDate toDate);

    void deleteById(HolidayId id);
}
