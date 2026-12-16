package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvanceStatus;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.SalaryAdvanceEntity;

public interface SpringDataSalaryAdvanceRepository
        extends JpaRepository<SalaryAdvanceEntity, UUID>, JpaSpecificationExecutor<SalaryAdvanceEntity> {

    List<SalaryAdvanceEntity> findByStatusAndAdvanceDateLessThanEqualOrderByAdvanceDateAscCreatedAtAsc(
            SalaryAdvanceStatus status,
            LocalDate upToDate
    );
}
