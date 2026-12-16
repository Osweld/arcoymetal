package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.mapper;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollLineItemDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollItemId;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollLineItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollLineItemId;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollRun;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollRunId;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.PayrollItemEntity;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.PayrollLineItemEntity;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.PayrollRunEntity;

@Component
public class PayrollRunPersistenceMapper {

    public PayrollRunEntity toEntity(PayrollRun run) {
        return new PayrollRunEntity(
                run.getId().value(),
                run.getPeriodStart(),
                run.getPeriodEnd(),
                run.getFrequency(),
                run.getDescription(),
                run.getStatus(),
                run.getEmployeeCount(),
                run.getTotalGross(),
                run.getTotalDeductions(),
                run.getTotalNet(),
                run.getTotalEmployerContributions(),
                run.getLastCalculatedAt(),
                run.getFinalizedAt(),
                run.getFinalizedBy()
        );
    }

    public PayrollItemEntity toItemEntity(UUID payrollRunId, PayrollItem item) {
        return new PayrollItemEntity(
                item.getId().value(),
                payrollRunId,
                item.getEmployeeId(),
                item.getEmployeeFullName(),
                item.getEmployeeDui(),
                item.getEmployeeNit(),
                item.getEmployeeIsss(),
                item.getEmployeeNup(),
                item.getPensionFundInstitution(),
                item.getContractType(),
                item.getJobTitle(),
                item.getReferenceBaseSalary(),
                item.getCoveredDays(),
                item.getGrossEarnings(),
                item.getAttendanceDeductions(),
                item.getIsssEmployee(),
                item.getAfpEmployee(),
                item.getIsrWithholding(),
                item.getTotalDeductions(),
                item.getNetPay(),
                item.getEmployerContributions()
        );
    }

    public PayrollLineItemEntity toLineItemEntity(UUID payrollItemId, PayrollLineItem line) {
        return new PayrollLineItemEntity(
                line.id().value(),
                payrollItemId,
                line.lineOrder(),
                line.lineType(),
                line.conceptCode(),
                line.description(),
                line.quantity(),
                line.unit(),
                line.amount()
        );
    }

    public PayrollRun toDomain(
            PayrollRunEntity runEntity,
            List<PayrollItemEntity> itemEntities,
            Map<UUID, List<PayrollLineItemEntity>> linesByItemId
    ) {
        List<PayrollItem> items = itemEntities.stream()
                .map(itemEntity -> toDomainItem(
                        itemEntity,
                        linesByItemId.getOrDefault(itemEntity.getId(), List.of())
                ))
                .toList();

        return PayrollRun.reconstitute(
                new PayrollRunId(runEntity.getId()),
                runEntity.getPeriodStart(),
                runEntity.getPeriodEnd(),
                runEntity.getFrequency(),
                runEntity.getDescription(),
                runEntity.getStatus(),
                runEntity.getEmployeeCount(),
                runEntity.getTotalGross(),
                runEntity.getTotalDeductions(),
                runEntity.getTotalNet(),
                runEntity.getTotalEmployerContributions(),
                runEntity.getLastCalculatedAt(),
                runEntity.getFinalizedAt(),
                runEntity.getFinalizedBy(),
                items
        );
    }

    public PayrollItem toDomainItem(PayrollItemEntity entity, List<PayrollLineItemEntity> lineEntities) {
        List<PayrollLineItem> lines = lineEntities.stream()
                .map(this::toDomainLineItem)
                .toList();

        return PayrollItem.reconstitute(
                new PayrollItemId(entity.getId()),
                entity.getEmployeeId(),
                entity.getEmployeeFullName(),
                entity.getEmployeeDui(),
                entity.getEmployeeNit(),
                entity.getEmployeeIsss(),
                entity.getEmployeeNup(),
                entity.getPensionFundInstitution(),
                entity.getContractType(),
                entity.getJobTitle(),
                entity.getReferenceBaseSalary(),
                entity.getCoveredDays(),
                entity.getGrossEarnings(),
                entity.getAttendanceDeductions(),
                entity.getIsssEmployee(),
                entity.getAfpEmployee(),
                entity.getIsrWithholding(),
                entity.getTotalDeductions(),
                entity.getNetPay(),
                entity.getEmployerContributions(),
                lines
        );
    }

    public PayrollLineItem toDomainLineItem(PayrollLineItemEntity entity) {
        return new PayrollLineItem(
                new PayrollLineItemId(entity.getId()),
                entity.getLineOrder(),
                entity.getLineType(),
                entity.getConceptCode(),
                entity.getDescription(),
                entity.getQuantity(),
                entity.getUnit(),
                entity.getAmount()
        );
    }

    public PayrollRunSummaryDetails toSummaryDetails(PayrollRunEntity entity) {
        return new PayrollRunSummaryDetails(
                entity.getId(),
                entity.getPeriodStart(),
                entity.getPeriodEnd(),
                entity.getFrequency(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getEmployeeCount(),
                entity.getTotalGross(),
                entity.getTotalDeductions(),
                entity.getTotalNet(),
                entity.getTotalEmployerContributions(),
                entity.getLastCalculatedAt(),
                entity.getFinalizedAt(),
                entity.getFinalizedBy()
        );
    }

    public PayrollRunDetails toRunDetails(PayrollRunEntity runEntity, List<PayrollItemEntity> itemEntities) {
        List<PayrollItemSummaryDetails> items = itemEntities.stream()
                .map(this::toItemSummaryDetails)
                .toList();

        return new PayrollRunDetails(
                runEntity.getId(),
                runEntity.getPeriodStart(),
                runEntity.getPeriodEnd(),
                runEntity.getFrequency(),
                runEntity.getDescription(),
                runEntity.getStatus(),
                runEntity.getEmployeeCount(),
                runEntity.getTotalGross(),
                runEntity.getTotalDeductions(),
                runEntity.getTotalNet(),
                runEntity.getTotalEmployerContributions(),
                runEntity.getLastCalculatedAt(),
                runEntity.getFinalizedAt(),
                runEntity.getFinalizedBy(),
                items
        );
    }

    public PayrollItemSummaryDetails toItemSummaryDetails(PayrollItemEntity entity) {
        return new PayrollItemSummaryDetails(
                entity.getId(),
                entity.getEmployeeId(),
                entity.getEmployeeFullName(),
                entity.getEmployeeDui(),
                entity.getContractType(),
                entity.getJobTitle(),
                entity.getReferenceBaseSalary(),
                entity.getCoveredDays(),
                entity.getGrossEarnings(),
                entity.getAttendanceDeductions(),
                entity.getIsssEmployee(),
                entity.getAfpEmployee(),
                entity.getIsrWithholding(),
                entity.getTotalDeductions(),
                entity.getNetPay(),
                entity.getEmployerContributions()
        );
    }

    public PayrollItemDetails toItemDetails(PayrollItemEntity entity, List<PayrollLineItemEntity> lineEntities) {
        List<PayrollLineItemDetails> lines = lineEntities.stream()
                .map(line -> new PayrollLineItemDetails(
                        line.getId(),
                        line.getLineOrder(),
                        line.getLineType(),
                        line.getConceptCode(),
                        line.getDescription(),
                        line.getQuantity(),
                        line.getUnit(),
                        line.getAmount()
                ))
                .toList();

        return new PayrollItemDetails(
                entity.getId(),
                entity.getPayrollRunId(),
                entity.getEmployeeId(),
                entity.getEmployeeFullName(),
                entity.getEmployeeDui(),
                entity.getEmployeeNit(),
                entity.getEmployeeIsss(),
                entity.getEmployeeNup(),
                entity.getPensionFundInstitution(),
                entity.getContractType(),
                entity.getJobTitle(),
                entity.getReferenceBaseSalary(),
                entity.getCoveredDays(),
                entity.getGrossEarnings(),
                entity.getAttendanceDeductions(),
                entity.getIsssEmployee(),
                entity.getAfpEmployee(),
                entity.getIsrWithholding(),
                entity.getTotalDeductions(),
                entity.getNetPay(),
                entity.getEmployerContributions(),
                lines
        );
    }
}
