package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.adapter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunRepository;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollLineItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollRun;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollStatus;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.PayrollItemEntity;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.PayrollLineItemEntity;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.PayrollRunEntity;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.mapper.PayrollRunPersistenceMapper;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.repository.SpringDataPayrollItemRepository;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.repository.SpringDataPayrollLineItemRepository;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.repository.SpringDataPayrollRunRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class PayrollRunPersistenceAdapter implements PayrollRunRepository {

    private final SpringDataPayrollRunRepository runRepository;
    private final SpringDataPayrollItemRepository itemRepository;
    private final SpringDataPayrollLineItemRepository lineItemRepository;
    private final PayrollRunPersistenceMapper mapper;

    @Override
    public PayrollRun save(PayrollRun payrollRun) {
        UUID runId = payrollRun.getId().value();

        Optional<PayrollRunEntity> existingOpt = runRepository.findById(runId);
        PayrollRunEntity runEntity;
        if (existingOpt.isPresent()) {
            runEntity = existingOpt.get();
            runEntity.updateSummaryState(
                    payrollRun.getStatus(),
                    payrollRun.getEmployeeCount(),
                    payrollRun.getTotalGross(),
                    payrollRun.getTotalDeductions(),
                    payrollRun.getTotalNet(),
                    payrollRun.getTotalEmployerContributions(),
                    payrollRun.getLastCalculatedAt(),
                    payrollRun.getFinalizedAt(),
                    payrollRun.getFinalizedBy()
            );
            runRepository.save(runEntity);

            // Idempotent replacement: remove previous lines & items before reinserting
            lineItemRepository.deleteByPayrollRunId(runId);
            itemRepository.deleteByPayrollRunId(runId);
            itemRepository.flush();
        } else {
            runEntity = mapper.toEntity(payrollRun);
            runRepository.save(runEntity);
            runRepository.flush();
        }

        List<PayrollItemEntity> itemEntities = new ArrayList<>();
        List<PayrollLineItemEntity> lineEntities = new ArrayList<>();
        for (PayrollItem item : payrollRun.getItems()) {
            itemEntities.add(mapper.toItemEntity(runId, item));
            for (PayrollLineItem line : item.getLineItems()) {
                lineEntities.add(mapper.toLineItemEntity(item.getId().value(), line));
            }
        }

        if (!itemEntities.isEmpty()) {
            itemRepository.saveAll(itemEntities);
            itemRepository.flush();
        }
        if (!lineEntities.isEmpty()) {
            lineItemRepository.saveAll(lineEntities);
            lineItemRepository.flush();
        }

        return payrollRun;
    }

    @Override
    public Optional<PayrollRun> findById(UUID payrollRunId) {
        return runRepository.findById(payrollRunId).map(runEntity -> {
            List<PayrollItemEntity> items = itemRepository.findByPayrollRunIdOrderByEmployeeFullNameAsc(payrollRunId);
            Map<UUID, List<PayrollLineItemEntity>> linesByItemId = Map.of();
            if (!items.isEmpty()) {
                List<UUID> itemIds = items.stream().map(PayrollItemEntity::getId).toList();
                linesByItemId = lineItemRepository
                        .findByPayrollItemIdInOrderByPayrollItemIdAscLineOrderAsc(itemIds)
                        .stream()
                        .collect(Collectors.groupingBy(
                                PayrollLineItemEntity::getPayrollItemId,
                                LinkedHashMap::new,
                                Collectors.toList()
                        ));
            }
            return mapper.toDomain(runEntity, items, linesByItemId);
        });
    }

    @Override
    public boolean existsOverlappingRange(LocalDate periodStart, LocalDate periodEnd) {
        return runRepository.existsOverlappingRange(periodStart, periodEnd);
    }

    @Override
    public List<UUID> findDraftRunIds() {
        return runRepository.findIdsByStatus(PayrollStatus.DRAFT);
    }

    @Override
    public boolean existsFinalizedCoveringEmployeeDate(UUID employeeId, LocalDate date) {
        return runRepository.existsFinalizedCoveringEmployeeDate(employeeId, date);
    }

    @Override
    public boolean existsFinalizedCoveringAnyDate(LocalDate date) {
        return runRepository.existsFinalizedCoveringDate(date);
    }
}
