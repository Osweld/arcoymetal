package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.adapter;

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

import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.application.query.SearchAttendanceIncidentsQuery;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncidentId;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentStatus;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.entity.AttendanceIncidentEntity;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.mapper.AttendanceIncidentPersistenceMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.repository.SpringDataAttendanceIncidentRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AttendanceIncidentPersistenceAdapter implements AttendanceIncidentRepository {

    private final SpringDataAttendanceIncidentRepository jpaRepository;
    private final AttendanceIncidentPersistenceMapper mapper;

    @Override
    public AttendanceIncident save(AttendanceIncident incident) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(incident)));
    }

    @Override
    public Optional<AttendanceIncident> findById(AttendanceIncidentId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<AttendanceIncident> findByEmployeeIdAndDate(UUID employeeId, LocalDate incidentDate) {
        return jpaRepository.findByEmployeeIdAndIncidentDate(employeeId, incidentDate).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsApprovedOnDate(LocalDate incidentDate) {
        return jpaRepository.existsByIncidentDateAndStatus(incidentDate, IncidentStatus.APPROVED);
    }

    @Override
    public PageResult<AttendanceIncident> search(SearchAttendanceIncidentsQuery query) {
        Specification<AttendanceIncidentEntity> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query.employeeId() != null) {
                predicates.add(cb.equal(root.get("employeeId"), query.employeeId()));
            }
            if (query.fromDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("incidentDate"), query.fromDate()));
            }
            if (query.toDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("incidentDate"), query.toDate()));
            }
            if (query.incidentType() != null) {
                predicates.add(cb.equal(root.get("incidentType"), query.incidentType()));
            }
            if (query.status() != null) {
                predicates.add(cb.equal(root.get("status"), query.status()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageable = PageRequest.of(
                query.page(),
                query.size(),
                Sort.by(Sort.Order.desc("incidentDate"), Sort.Order.desc("createdAt"))
        );

        Page<AttendanceIncidentEntity> page = jpaRepository.findAll(spec, pageable);
        List<AttendanceIncident> content = page.getContent().stream()
                .map(mapper::toDomain)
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
    public List<AttendanceIncident> findApprovedByEmployeeAndDateRange(
            UUID employeeId,
            LocalDate fromDate,
            LocalDate toDate
    ) {
        return jpaRepository
                .findByEmployeeIdAndStatusAndIncidentDateBetweenOrderByIncidentDateAscStartTimeAsc(
                        employeeId, IncidentStatus.APPROVED, fromDate, toDate
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<AttendanceIncident> findApprovedByDateRange(LocalDate fromDate, LocalDate toDate) {
        return jpaRepository
                .findByStatusAndIncidentDateBetweenOrderByIncidentDateAscStartTimeAsc(
                        IncidentStatus.APPROVED, fromDate, toDate
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
