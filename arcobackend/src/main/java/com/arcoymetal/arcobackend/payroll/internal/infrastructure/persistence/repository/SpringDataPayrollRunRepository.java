package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollStatus;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.PayrollRunEntity;

public interface SpringDataPayrollRunRepository
        extends JpaRepository<PayrollRunEntity, UUID>, JpaSpecificationExecutor<PayrollRunEntity> {

    @Query("""
            SELECT CASE WHEN COUNT(pr) > 0 THEN true ELSE false END
            FROM PayrollRunEntity pr
            WHERE pr.periodStart <= :periodEnd
              AND pr.periodEnd >= :periodStart
            """)
    boolean existsOverlappingRange(
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd
    );

    @Query("SELECT pr.id FROM PayrollRunEntity pr WHERE pr.status = :status ORDER BY pr.periodStart ASC")
    List<UUID> findIdsByStatus(@Param("status") PayrollStatus status);

    @Query("""
            SELECT CASE WHEN COUNT(pr) > 0 THEN true ELSE false END
            FROM PayrollRunEntity pr
            WHERE pr.status = com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollStatus.FINALIZED
              AND pr.periodStart <= :date
              AND pr.periodEnd >= :date
            """)
    boolean existsFinalizedCoveringDate(@Param("date") LocalDate date);

    @Query("""
            SELECT CASE WHEN COUNT(pi) > 0 THEN true ELSE false END
            FROM PayrollItemEntity pi, PayrollRunEntity pr
            WHERE pi.payrollRunId = pr.id
              AND pr.status = com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollStatus.FINALIZED
              AND pi.employeeId = :employeeId
              AND pr.periodStart <= :date
              AND pr.periodEnd >= :date
            """)
    boolean existsFinalizedCoveringEmployeeDate(
            @Param("employeeId") UUID employeeId,
            @Param("date") LocalDate date
    );
}
