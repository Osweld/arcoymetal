package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollConceptCode;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollLineType;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollUnit;
import com.arcoymetal.arcobackend.shared.infrastructure.persistence.entity.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payroll_line_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PayrollLineItemEntity extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "payroll_item_id", nullable = false, updatable = false)
    private UUID payrollItemId;

    @Column(name = "line_order", nullable = false)
    private int lineOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "line_type", nullable = false, length = 30)
    private PayrollLineType lineType;

    @Enumerated(EnumType.STRING)
    @Column(name = "concept_code", nullable = false, length = 60)
    private PayrollConceptCode conceptCode;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @Column(name = "quantity", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit", nullable = false, length = 20)
    private PayrollUnit unit;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
}
