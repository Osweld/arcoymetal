package com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arcoymetal.arcobackend.employee.internal.domain.employment.EmploymentStatus;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.entity.EmploymentPeriodEntity;

public interface SpringDataEmploymentPeriodRepository extends JpaRepository<EmploymentPeriodEntity, UUID> {

    boolean existsByEmployeeIdAndStatus(UUID employeeId, EmploymentStatus status);

    boolean existsByEmployeeIdAndStatusAndEndDateGreaterThanEqual(
            UUID employeeId,
            EmploymentStatus status,
            LocalDate startDate
    );

    List<EmploymentPeriodEntity> findByEmployeeIdOrderByStartDateDescCreatedAtDesc(UUID employeeId);

    List<EmploymentPeriodEntity> findByEmployeeIdIn(Collection<UUID> employeeIds);

    List<EmploymentPeriodEntity> findByStatusAndStartDateLessThanEqual(
            EmploymentStatus status,
            LocalDate referenceDate
    );

    Optional<EmploymentPeriodEntity> findByEmployeeIdAndStatusAndStartDateLessThanEqual(
            UUID employeeId,
            EmploymentStatus status,
            LocalDate referenceDate
    );

    @Query("""
            SELECT CASE WHEN COUNT(ep) > 0 THEN true ELSE false END
            FROM EmploymentPeriodEntity ep
            WHERE ep.employeeId = :employeeId
              AND ep.startDate <= :date
              AND (ep.endDate IS NULL OR ep.endDate >= :date)
            """)
    boolean existsCoveringPeriodAt(@Param("employeeId") UUID employeeId, @Param("date") LocalDate date);

    @Query("""
            SELECT ep
            FROM EmploymentPeriodEntity ep
            WHERE ep.startDate <= :periodEnd
              AND (ep.endDate IS NULL OR ep.endDate >= :periodStart)
            ORDER BY ep.employeeId ASC, ep.startDate ASC
            """)
    List<EmploymentPeriodEntity> findAllCoveringRange(
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd
    );

}
