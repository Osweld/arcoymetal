package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentStatus;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.entity.AttendanceIncidentEntity;

public interface SpringDataAttendanceIncidentRepository
        extends JpaRepository<AttendanceIncidentEntity, UUID>, JpaSpecificationExecutor<AttendanceIncidentEntity> {

    List<AttendanceIncidentEntity> findByEmployeeIdAndIncidentDate(UUID employeeId, LocalDate incidentDate);

    boolean existsByIncidentDateAndStatus(LocalDate incidentDate, IncidentStatus status);

    List<AttendanceIncidentEntity> findByEmployeeIdAndStatusAndIncidentDateBetweenOrderByIncidentDateAscStartTimeAsc(
            UUID employeeId,
            IncidentStatus status,
            LocalDate fromDate,
            LocalDate toDate
    );

    List<AttendanceIncidentEntity> findByStatusAndIncidentDateBetweenOrderByIncidentDateAscStartTimeAsc(
            IncidentStatus status,
            LocalDate fromDate,
            LocalDate toDate
    );
}
