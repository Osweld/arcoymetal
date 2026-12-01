package com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.entity.EmploymentChangeRemovalAuditEntity;

public interface SpringDataEmploymentChangeRemovalAuditRepository
        extends JpaRepository<EmploymentChangeRemovalAuditEntity, UUID> {
}
