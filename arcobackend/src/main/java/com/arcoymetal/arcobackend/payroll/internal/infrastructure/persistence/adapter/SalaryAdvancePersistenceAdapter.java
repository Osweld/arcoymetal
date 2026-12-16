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

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.SalaryAdvanceRepository;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListSalaryAdvancesQuery;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvance;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvanceId;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvanceStatus;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity.SalaryAdvanceEntity;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.repository.SpringDataSalaryAdvanceRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class SalaryAdvancePersistenceAdapter implements SalaryAdvanceRepository {

    private final SpringDataSalaryAdvanceRepository repository;

    @Override
    public SalaryAdvance save(SalaryAdvance advance) {
        UUID id = advance.getId().value();
        Optional<SalaryAdvanceEntity> existing = repository.findById(id);
        if (existing.isPresent()) {
            SalaryAdvanceEntity entity = existing.get();
            entity.updateState(
                    advance.getStatus(),
                    advance.getAppliedPayrollRunId(),
                    advance.getAppliedAmount(),
                    advance.getAppliedAt(),
                    advance.getCancelledAt(),
                    advance.getCancelledBy(),
                    advance.getCancellationReason()
            );
            repository.save(entity);
        } else {
            repository.save(toEntity(advance));
        }
        return advance;
    }

    @Override
    public void saveAll(List<SalaryAdvance> advances) {
        for (SalaryAdvance advance : advances) {
            save(advance);
        }
    }

    @Override
    public Optional<SalaryAdvance> findById(UUID advanceId) {
        return repository.findById(advanceId).map(SalaryAdvancePersistenceAdapter::toDomain);
    }

    @Override
    public List<SalaryAdvance> findPendingUpToDate(LocalDate upToDate) {
        return repository
                .findByStatusAndAdvanceDateLessThanEqualOrderByAdvanceDateAscCreatedAtAsc(
                        SalaryAdvanceStatus.PENDING,
                        upToDate
                )
                .stream()
                .map(SalaryAdvancePersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public PageResult<SalaryAdvance> search(ListSalaryAdvancesQuery query) {
        Specification<SalaryAdvanceEntity> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query.employeeId() != null) {
                predicates.add(cb.equal(root.get("employeeId"), query.employeeId()));
            }
            if (query.status() != null) {
                predicates.add(cb.equal(root.get("status"), query.status()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        PageRequest pageable = PageRequest.of(
                query.page(),
                query.size(),
                Sort.by(Sort.Order.desc("advanceDate"), Sort.Order.desc("createdAt"))
        );

        Page<SalaryAdvanceEntity> page = repository.findAll(spec, pageable);
        List<SalaryAdvance> content = page.getContent().stream()
                .map(SalaryAdvancePersistenceAdapter::toDomain)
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

    private static SalaryAdvanceEntity toEntity(SalaryAdvance advance) {
        return new SalaryAdvanceEntity(
                advance.getId().value(),
                advance.getEmployeeId(),
                advance.getAdvanceDate(),
                advance.getAmount(),
                advance.getNotes(),
                advance.getStatus(),
                advance.getAppliedPayrollRunId(),
                advance.getAppliedAmount(),
                advance.getAppliedAt(),
                advance.getCancelledAt(),
                advance.getCancelledBy(),
                advance.getCancellationReason()
        );
    }

    private static SalaryAdvance toDomain(SalaryAdvanceEntity entity) {
        return SalaryAdvance.reconstitute(
                new SalaryAdvanceId(entity.getId()),
                entity.getEmployeeId(),
                entity.getAdvanceDate(),
                entity.getAmount(),
                entity.getNotes(),
                entity.getStatus(),
                entity.getAppliedPayrollRunId(),
                entity.getAppliedAmount(),
                entity.getAppliedAt(),
                entity.getCancelledAt(),
                entity.getCancelledBy(),
                entity.getCancellationReason()
        );
    }
}
