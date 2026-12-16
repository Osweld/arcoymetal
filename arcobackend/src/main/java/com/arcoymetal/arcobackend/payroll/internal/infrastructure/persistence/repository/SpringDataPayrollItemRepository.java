package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.PayrollItemEntity;

public interface SpringDataPayrollItemRepository extends JpaRepository<PayrollItemEntity, UUID> {

    List<PayrollItemEntity> findByPayrollRunIdOrderByEmployeeFullNameAsc(UUID payrollRunId);

    Optional<PayrollItemEntity> findByIdAndPayrollRunId(UUID id, UUID payrollRunId);

    @Modifying
    @Query("DELETE FROM PayrollItemEntity pi WHERE pi.payrollRunId = :payrollRunId")
    void deleteByPayrollRunId(@Param("payrollRunId") UUID payrollRunId);
}
