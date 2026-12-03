package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.adapter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.HolidayRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.Holiday;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.HolidayId;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.mapper.HolidayPersistenceMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.repository.SpringDataHolidayRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class HolidayPersistenceAdapter implements HolidayRepository {

    private final SpringDataHolidayRepository jpaRepository;
    private final HolidayPersistenceMapper mapper;

    @Override
    public Holiday save(Holiday holiday) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(holiday)));
    }

    @Override
    public Optional<Holiday> findById(HolidayId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByDate(LocalDate holidayDate) {
        return jpaRepository.existsByHolidayDate(holidayDate);
    }

    @Override
    public boolean existsByDateAndIdNot(LocalDate holidayDate, HolidayId excludedId) {
        return jpaRepository.existsByHolidayDateAndIdNot(holidayDate, excludedId.value());
    }

    @Override
    public List<Holiday> findAllOrdered() {
        return jpaRepository.findAllByOrderByHolidayDateAsc().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Holiday> findByDateRange(LocalDate fromDate, LocalDate toDate) {
        return jpaRepository.findByHolidayDateBetweenOrderByHolidayDateAsc(fromDate, toDate).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(HolidayId id) {
        jpaRepository.deleteById(id.value());
    }
}
