package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.entity.HolidayEntity;

public interface SpringDataHolidayRepository extends JpaRepository<HolidayEntity, UUID> {

    boolean existsByHolidayDate(LocalDate holidayDate);

    boolean existsByHolidayDateAndIdNot(LocalDate holidayDate, UUID id);

    List<HolidayEntity> findAllByOrderByHolidayDateAsc();

    List<HolidayEntity> findByHolidayDateBetweenOrderByHolidayDateAsc(LocalDate fromDate, LocalDate toDate);
}
