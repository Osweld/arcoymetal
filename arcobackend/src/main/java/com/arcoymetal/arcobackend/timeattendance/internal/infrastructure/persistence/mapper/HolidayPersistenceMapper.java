package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.Holiday;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.HolidayId;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.entity.HolidayEntity;

@Component
public class HolidayPersistenceMapper {

    public HolidayEntity toEntity(Holiday holiday) {
        return new HolidayEntity(
                holiday.getId().value(),
                holiday.getHolidayDate(),
                holiday.getName(),
                holiday.getDescription()
        );
    }

    public Holiday toDomain(HolidayEntity entity) {
        return Holiday.reconstitute(
                HolidayId.of(entity.getId()),
                entity.getHolidayDate(),
                entity.getName(),
                entity.getDescription()
        );
    }
}
