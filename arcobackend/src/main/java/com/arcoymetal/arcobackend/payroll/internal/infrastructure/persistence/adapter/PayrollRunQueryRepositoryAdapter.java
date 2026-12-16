package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.adapter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import jakarta.persistence.criteria.Predicate;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunQueryRepository;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListPayrollRunsQuery;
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
public class PayrollRunQueryRepositoryAdapter implements PayrollRunQueryRepository {

    private final SpringDataPayrollRunRepository runRepository;
    private final SpringDataPayrollItemRepository itemRepository;
    private final SpringDataPayrollLineItemRepository lineItemRepository;
    private final PayrollRunPersistenceMapper mapper;

    @Override
    public PageResult<PayrollRunSummaryDetails> search(ListPayrollRunsQuery query) {
        Specification<PayrollRunEntity> spec = (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query.status() != null) {
                predicates.add(cb.equal(root.get("status"), query.status()));
            }
            if (query.frequency() != null) {
                predicates.add(cb.equal(root.get("frequency"), query.frequency()));
            }
            if (query.year() != null) {
                LocalDate yearStart = LocalDate.of(query.year(), 1, 1);
                LocalDate yearEnd = LocalDate.of(query.year(), 12, 31);
                predicates.add(cb.greaterThanOrEqualTo(root.get("periodEnd"), yearStart));
                predicates.add(cb.lessThanOrEqualTo(root.get("periodStart"), yearEnd));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        PageRequest pageable = PageRequest.of(
                query.page(),
                query.size(),
                Sort.by(Sort.Order.desc("periodStart"), Sort.Order.desc("createdAt"))
        );

        Page<PayrollRunEntity> page = runRepository.findAll(spec, pageable);

        List<PayrollRunSummaryDetails> content = page.getContent().stream()
                .map(mapper::toSummaryDetails)
                .toList();

        return new PageResult<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }

    @Override
    public Optional<PayrollRunDetails> findDetailById(UUID payrollRunId) {
        return runRepository.findById(payrollRunId).map(runEntity -> {
            List<PayrollItemEntity> items = itemRepository.findByPayrollRunIdOrderByEmployeeFullNameAsc(payrollRunId);
            return mapper.toRunDetails(runEntity, items);
        });
    }

    @Override
    public Optional<PayrollItemDetails> findItemDetail(UUID payrollRunId, UUID payrollItemId) {
        return itemRepository.findByIdAndPayrollRunId(payrollItemId, payrollRunId).map(itemEntity -> {
            List<PayrollLineItemEntity> lines = lineItemRepository
                    .findByPayrollItemIdOrderByLineOrderAsc(payrollItemId);
            return mapper.toItemDetails(itemEntity, lines);
        });
    }
}
