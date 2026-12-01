package com.arcoymetal.arcobackend.employee.internal.infrastructure.api;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.api.InitialAdminEmployeeProvisioner;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.Address;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.AddressLine;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.BirthDate;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.DUI;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.DistrictId;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.Email;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.Employee;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.EmployeeId;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.Gender;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.Name;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.PensionFundInstitution;
import com.arcoymetal.arcobackend.employee.internal.domain.employee.PhoneNumber;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.entity.EmployeeEntity;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.mapper.EmployeePersistenceMapper;
import com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.repository.SpringDataEmployeeRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InitialAdminEmployeeProvisionerImpl implements InitialAdminEmployeeProvisioner {

    private static final LocalDate DEFAULT_BIRTH_DATE = LocalDate.of(1990, 1, 1);
    private static final String DEFAULT_ADDRESS_LINE = "Metapán, Santa Ana";
    private static final String DEFAULT_DISTRICT_ID = "SA3402";

    private final SpringDataEmployeeRepository employeeRepository;
    private final EmployeePersistenceMapper employeePersistenceMapper;
    private final Clock clock;

    @Override
    @Transactional
    public UUID provisionIfAbsent(BootstrapEmployeeData data) {
        Objects.requireNonNull(data, "BootstrapEmployeeData cannot be null");

        String normalizedEmail = data.email().trim().toLowerCase(Locale.ROOT);
        Optional<EmployeeEntity> existingByEmail = employeeRepository.findByEmail(normalizedEmail);
        if (existingByEmail.isPresent()) {
            return existingByEmail.get().getId();
        }

        DUI normalizedDui = new DUI(data.dui());
        Optional<EmployeeEntity> existingByDui = employeeRepository.findByDui(normalizedDui.value());
        if (existingByDui.isPresent()) {
            return existingByDui.get().getId();
        }

        String districtId = (data.districtId() == null || data.districtId().isBlank())
                ? DEFAULT_DISTRICT_ID
                : data.districtId().trim();

        Employee employee = Employee.create(
                EmployeeId.generate(),
                new Name(data.firstName(), data.lastName()),
                new Email(normalizedEmail),
                new PhoneNumber(data.phoneNumber()),
                Gender.MALE,
                new BirthDate(DEFAULT_BIRTH_DATE),
                new Address(new AddressLine(DEFAULT_ADDRESS_LINE), new DistrictId(districtId)),
                normalizedDui,
                null,
                null,
                null,
                PensionFundInstitution.AFP_CONFIA,
                clock
        );

        EmployeeEntity saved = employeeRepository.save(employeePersistenceMapper.toEntity(employee));
        return saved.getId();
    }
}
