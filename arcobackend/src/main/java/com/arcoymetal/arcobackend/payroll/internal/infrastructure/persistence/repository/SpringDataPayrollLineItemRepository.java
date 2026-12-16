package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.PayrollLineItemEntity;

public interface SpringDataPayrollLineItemRepository extends JpaRepository<PayrollLineItemEntity, UUID> {

    List<PayrollLineItemEntity> findByPayrollItemIdOrderByLineOrderAsc(UUID payrollItemId);

    List<PayrollLineItemEntity> findByPayrollItemIdInOrderByPayrollItemIdAscLineOrderAsc(Collection<UUID> payrollItemIds);

    @Modifying
    @Query("""
            DELETE FROM PayrollLineItemEntity pli
            WHERE pli.payrollItemId IN (
                SELECT pi.id FROM PayrollItemEntity pi WHERE pi.payrollRunId = :payrollRunId
            )
            """)
    void deleteByPayrollRunId(@Param("payrollRunId") UUID payrollRunId);
}
