package com.arcoymetal.arcobackend.payroll;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.arcoymetal.arcobackend.TestcontainersConfiguration;
import com.arcoymetal.arcobackend.payroll.api.PayrollPeriodLockProvider;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.scheduling.DailyDraftPayrollRecalculationJob;
import com.arcoymetal.arcobackend.shared.infrastructure.security.AuthenticatedUserPrincipal;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class PayrollModuleIntegrationTest {

    private static final String VALID_DISTRICT_ID = "AH0101";

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PayrollPeriodLockProvider payrollPeriodLockProvider;

    @Autowired
    private DailyDraftPayrollRecalculationJob dailyDraftPayrollRecalculationJob;

    private MockMvc mockMvc;

    private UUID adminUserId;
    private UUID managerUserId;
    private EmployeeFixture fullTimeEmployee;
    private EmployeeFixture contractorEmployee;
    private EmployeeFixture terminatedEmployee;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        cleanDatabase();

        adminUserId = UUID.randomUUID();
        managerUserId = UUID.randomUUID();

        fullTimeEmployee = insertEmployee(
                "Carlos", "Mendoza", "061111111", "AFP_CONFIA",
                LocalDate.of(2025, 1, 1), null, "ACTIVE",
                "Soldador Senior", "FULL_TIME", new BigDecimal("1200.00")
        );
        contractorEmployee = insertEmployee(
                "Elena", "Vargas", "062222222", "ISP",
                LocalDate.of(2025, 1, 1), null, "ACTIVE",
                "Asesora Estructural", "CONTRACTOR", new BigDecimal("1000.00")
        );
        terminatedEmployee = insertEmployee(
                "Roberto", "Castro", "063333333", "AFP_CRECER",
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 8, 10), "TERMINATED",
                "Auxiliar de Planta", "FULL_TIME", new BigDecimal("600.00")
        );
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    private void cleanDatabase() {
        jdbcTemplate.execute("DELETE FROM salary_advances");
        jdbcTemplate.execute("DELETE FROM payroll_line_items");
        jdbcTemplate.execute("DELETE FROM payroll_items");
        jdbcTemplate.execute("DELETE FROM payroll_runs");
        jdbcTemplate.execute("DELETE FROM attendance_incidents");
        jdbcTemplate.execute("DELETE FROM holidays");
        jdbcTemplate.execute("DELETE FROM user_roles");
        jdbcTemplate.execute("DELETE FROM users");
        jdbcTemplate.execute("DELETE FROM employment_change");
        jdbcTemplate.execute("DELETE FROM employment_period");
        jdbcTemplate.execute("DELETE FROM employee");
    }

    @Test
    void shouldEnforceAdminOnlyRbacOnPayrollEndpoints() throws Exception {
        Authentication managerAuth = auth(managerUserId, "manager@arcoymetal.com.sv", "MANAGER");

        // Unauthenticated -> 401
        mockMvc.perform(get("/api/v1/payrolls"))
                .andExpect(status().isUnauthorized());

        // Manager -> 403 on list & create
        mockMvc.perform(get("/api/v1/payrolls").with(authentication(managerAuth)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/payrolls")
                        .with(authentication(managerAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "periodStart": "2026-08-01",
                                  "periodEnd": "2026-08-15",
                                  "frequency": "BIWEEKLY",
                                  "description": "Primera quincena agosto 2026"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRunFullPayrollLifecycleWithIdempotentRecalculationFinalizationAndCrossModuleLocks() throws Exception {
        Authentication adminAuth = auth(adminUserId, "admin@arcoymetal.com.sv", "ADMINISTRATOR");

        // 1. Create DRAFT biweekly payroll covering 2026-08-01..2026-08-15 (15 days)
        // Includes: fullTimeEmployee ($600 biweekly), contractorEmployee ($500 biweekly, 10% ISR),
        // and terminatedEmployee (covered 10/15 days of $300 biweekly = $200.00)
        MvcResult createResult = mockMvc.perform(post("/api/v1/payrolls")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "periodStart": "2026-08-01",
                                  "periodEnd": "2026-08-15",
                                  "frequency": "BIWEEKLY",
                                  "description": "Primera quincena agosto 2026"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.employeeCount").value(3))
                .andExpect(jsonPath("$.totalGross").value(1300.00))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        UUID payrollRunId = UUID.fromString(createdJson.get("id").asText());

        // 2. Global overlap rejection -> 409 Conflict
        mockMvc.perform(post("/api/v1/payrolls")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "periodStart": "2026-08-10",
                                  "periodEnd": "2026-08-25",
                                  "frequency": "MONTHLY",
                                  "description": "Solapada"
                                }
                                """))
                .andExpect(status().isConflict());

        // 3. List & Detail queries work
        mockMvc.perform(get("/api/v1/payrolls")
                        .param("status", "DRAFT")
                        .param("year", "2026")
                        .with(authentication(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        // 4. Record & approve 2 daytime overtime hours for fullTimeEmployee inside the period
        // hourlyRate = (1200 / 30) / 8 = $5.00; 2h * 2.00 * $5.00 = +$20.00 gross
        mockMvc.perform(post("/api/v1/attendance-incidents")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "incidentDate": "2026-08-05",
                                  "incidentType": "OVERTIME",
                                  "startTime": "17:00",
                                  "endTime": "19:00",
                                  "notes": "Montaje urgente"
                                }
                                """.formatted(fullTimeEmployee.employeeId())))
                .andExpect(status().isCreated());

        // 5. Manual recalculate in DRAFT -> picks up +$20.00 gross (totalGross = 1320.00)
        mockMvc.perform(post("/api/v1/payrolls/{id}/recalculate", payrollRunId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalGross").value(1320.00));

        Integer lineCountAfterFirstRecalc = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM payroll_line_items", Integer.class
        );

        // 6. Second manual recalculate + daily scheduled job -> 100% idempotent (same row count & totals)
        mockMvc.perform(post("/api/v1/payrolls/{id}/recalculate", payrollRunId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalGross").value(1320.00));

        dailyDraftPayrollRecalculationJob.recalculateDraftPayrollRuns();

        Integer lineCountAfterRepeatRecalc = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM payroll_line_items", Integer.class
        );
        assertThat(lineCountAfterRepeatRecalc).isEqualTo(lineCountAfterFirstRecalc);

        // 7. Fetch fresh run detail and inspect individual payslip item detail with line items
        MvcResult detailResult = mockMvc.perform(get("/api/v1/payrolls/{id}", payrollRunId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalGross").value(1320.00))
                .andReturn();

        JsonNode detailJson = objectMapper.readTree(detailResult.getResponse().getContentAsString());
        UUID fullTimeItemId = null;
        for (JsonNode item : detailJson.get("items")) {
            if (fullTimeEmployee.employeeId().toString().equals(item.get("employeeId").asText())) {
                fullTimeItemId = UUID.fromString(item.get("id").asText());
            }
        }
        assertThat(fullTimeItemId).isNotNull();

        mockMvc.perform(get("/api/v1/payrolls/{id}/items/{itemId}", payrollRunId, fullTimeItemId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grossEarnings").value(620.00))
                .andExpect(jsonPath("$.isssEmployee").value(15.00))
                .andExpect(jsonPath("$.lineItems").isArray());

        // 8. Finalize payroll -> FINALIZED, immutable, locks active
        mockMvc.perform(post("/api/v1/payrolls/{id}/finalize", payrollRunId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINALIZED"))
                .andExpect(jsonPath("$.finalizedBy").value(adminUserId.toString()))
                .andExpect(jsonPath("$.finalizedAt").isNotEmpty());

        // Cannot recalculate or finalize again -> 409 Conflict
        mockMvc.perform(post("/api/v1/payrolls/{id}/recalculate", payrollRunId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/v1/payrolls/{id}/finalize", payrollRunId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isConflict());

        // 9. Cross-module locks via PayrollPeriodLockProvider + SPI bridges
        assertThat(payrollPeriodLockProvider.isEmployeeDateLockedByFinalizedPayroll(
                fullTimeEmployee.employeeId(), LocalDate.of(2026, 8, 10)
        )).isTrue();
        assertThat(payrollPeriodLockProvider.isEmployeeDateLockedByFinalizedPayroll(
                fullTimeEmployee.employeeId(), LocalDate.of(2026, 8, 20)
        )).isFalse();

        // TimeAttendance blocked inside finalized range -> 409 Conflict
        mockMvc.perform(post("/api/v1/attendance-incidents")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "incidentDate": "2026-08-12",
                                  "incidentType": "TARDINESS",
                                  "quantity": 15,
                                  "notes": "Intento en periodo cerrado"
                                }
                                """.formatted(fullTimeEmployee.employeeId())))
                .andExpect(status().isConflict());

        // TimeAttendance allowed outside finalized range -> 201 Created
        mockMvc.perform(post("/api/v1/attendance-incidents")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "incidentDate": "2026-08-20",
                                  "incidentType": "TARDINESS",
                                  "quantity": 15,
                                  "notes": "Periodo abierto"
                                }
                                """.formatted(fullTimeEmployee.employeeId())))
                .andExpect(status().isCreated());

        // Employee salary change blocked inside finalized range -> 409 Conflict
        mockMvc.perform(post("/api/v1/employment-periods/{id}/changes", fullTimeEmployee.employmentPeriodId())
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "jobTitle": "Soldador Master",
                                  "contractType": "FULL_TIME",
                                  "baseSalary": 1400.00,
                                  "effectiveFrom": "2026-08-10"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRegisterApplyLockAndPreventDoubleDeductionOfSalaryAdvances() throws Exception {
        Authentication adminAuth = auth(adminUserId, "admin@arcoymetal.com.sv", "ADMINISTRATOR");
        Authentication managerAuth = auth(managerUserId, "manager@arcoymetal.com.sv", "MANAGER");

        // Manager forbidden on advances -> 403
        mockMvc.perform(get("/api/v1/payrolls/advances").with(authentication(managerAuth)))
                .andExpect(status().isForbidden());

        // 1. Register two advances for fullTimeEmployee: $75.00 active + $25.00 to cancel
        MvcResult adv1Res = mockMvc.perform(post("/api/v1/payrolls/advances")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "advanceDate": "2026-08-06",
                                  "amount": 75.00,
                                  "notes": "Anticipo gastos médicos"
                                }
                                """.formatted(fullTimeEmployee.employeeId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        UUID adv1Id = UUID.fromString(objectMapper.readTree(adv1Res.getResponse().getContentAsString()).get("id").asText());

        MvcResult adv2Res = mockMvc.perform(post("/api/v1/payrolls/advances")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "advanceDate": "2026-08-07",
                                  "amount": 25.00,
                                  "notes": "Duplicado"
                                }
                                """.formatted(fullTimeEmployee.employeeId())))
                .andExpect(status().isCreated())
                .andReturn();
        UUID adv2Id = UUID.fromString(objectMapper.readTree(adv2Res.getResponse().getContentAsString()).get("id").asText());

        // Cancel adv2 while PENDING -> CANCELLED
        mockMvc.perform(post("/api/v1/payrolls/advances/{id}/cancel", adv2Id)
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "reason": "Registro duplicado" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // 2. Create DRAFT biweekly payroll -> discounts $75.00 only (gross $600 untouched, ISSS $15 untouched)
        MvcResult createRun = mockMvc.perform(post("/api/v1/payrolls")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "periodStart": "2026-08-01",
                                  "periodEnd": "2026-08-15",
                                  "frequency": "BIWEEKLY",
                                  "description": "Planilla 08/2026 - 1.ª Quincena"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode runJson = objectMapper.readTree(createRun.getResponse().getContentAsString());
        UUID runId = UUID.fromString(runJson.get("id").asText());

        JsonNode ftItem = null;
        for (JsonNode item : runJson.get("items")) {
            if (fullTimeEmployee.employeeId().toString().equals(item.get("employeeId").asText())) {
                ftItem = item;
            }
        }
        assertThat(ftItem).isNotNull();
        // Gross = $600, ISSS = $15, AFP = $43.50, ISR base = $541.50 -> Tramo III (541.50 - 447.62)*0.20 + 30 = $48.78
        // Statutory deductions = 15 + 43.50 + 48.78 = 107.28; + $75.00 advance = 182.28; Net = 417.72
        assertThat(ftItem.get("grossEarnings").decimalValue()).isEqualByComparingTo("600.00");
        assertThat(ftItem.get("isssEmployee").decimalValue()).isEqualByComparingTo("15.00");
        assertThat(ftItem.get("totalDeductions").decimalValue()).isEqualByComparingTo("182.28");
        assertThat(ftItem.get("netPay").decimalValue()).isEqualByComparingTo("417.72");

        // 3. Finalize payroll -> adv1 becomes APPLIED & locked
        mockMvc.perform(post("/api/v1/payrolls/{id}/finalize", runId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINALIZED"));

        // Verify adv1 is APPLIED in listing
        mockMvc.perform(get("/api/v1/payrolls/advances")
                        .param("employeeId", fullTimeEmployee.employeeId().toString())
                        .param("status", "APPLIED")
                        .with(authentication(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(adv1Id.toString()))
                .andExpect(jsonPath("$.content[0].appliedAmount").value(75.00))
                .andExpect(jsonPath("$.content[0].appliedPayrollRunId").value(runId.toString()));

        // Cannot cancel an APPLIED advance -> 409 Conflict
        mockMvc.perform(post("/api/v1/payrolls/advances/{id}/cancel", adv1Id)
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "reason": "Intento tardío" }
                                """))
                .andExpect(status().isConflict());

        // Cannot register a new advance inside finalized period -> 409 Conflict
        mockMvc.perform(post("/api/v1/payrolls/advances")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "advanceDate": "2026-08-10",
                                  "amount": 30.00
                                }
                                """.formatted(fullTimeEmployee.employeeId())))
                .andExpect(status().isConflict());

        // 4. Next biweekly payroll does NOT re-discount the APPLIED advance
        MvcResult nextRun = mockMvc.perform(post("/api/v1/payrolls")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "periodStart": "2026-08-16",
                                  "periodEnd": "2026-08-31",
                                  "frequency": "BIWEEKLY",
                                  "description": "Planilla 08/2026 - 2.ª Quincena"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode nextRunJson = objectMapper.readTree(nextRun.getResponse().getContentAsString());
        for (JsonNode item : nextRunJson.get("items")) {
            if (fullTimeEmployee.employeeId().toString().equals(item.get("employeeId").asText())) {
                assertThat(item.get("totalDeductions").decimalValue()).isEqualByComparingTo("107.28");
                assertThat(item.get("netPay").decimalValue()).isEqualByComparingTo("492.72");
            }
        }
    }

    private Authentication auth(UUID userId, String email, String role) {
        AuthenticatedUserPrincipal principal = new AuthenticatedUserPrincipal(
                userId, UUID.randomUUID(), email, Set.of(role), false
        );
        return new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }

    private EmployeeFixture insertEmployee(
            String firstName,
            String lastName,
            String dui,
            String pensionInstitution,
            LocalDate startDate,
            LocalDate endDate,
            String status,
            String jobTitle,
            String contractType,
            BigDecimal baseSalary
    ) {
        UUID empId = UUID.randomUUID();
        UUID periodId = UUID.randomUUID();
        UUID changeId = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());

        jdbcTemplate.update(
                """
                INSERT INTO employee (
                    id, first_name, last_name, birth_date, gender,
                    dui, nit, isss, nup, pension_fund_institution,
                    email, phone_number, district_id, address_line, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                empId, firstName, lastName, Date.valueOf(LocalDate.of(1992, 5, 10)), "MALE",
                dui, null, null, null, pensionInstitution,
                firstName.toLowerCase() + "." + lastName.toLowerCase() + "@arcoymetal.com.sv",
                "70001234", VALID_DISTRICT_ID, "Metapán, Santa Ana", now, now
        );

        jdbcTemplate.update(
                """
                INSERT INTO employment_period (
                    employment_id, employee_id, start_date, end_date, status, termination_reason, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                periodId, empId, Date.valueOf(startDate),
                endDate != null ? Date.valueOf(endDate) : null,
                status, endDate != null ? "RESIGNATION" : null, now, now
        );

        jdbcTemplate.update(
                """
                INSERT INTO employment_change (
                    employment_change_id, employment_id, job_title, contract_type,
                    base_salary, effective_from, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                changeId, periodId, jobTitle, contractType,
                baseSalary, Date.valueOf(startDate), now, now
        );

        return new EmployeeFixture(empId, periodId);
    }

    private record EmployeeFixture(UUID employeeId, UUID employmentPeriodId) {
    }
}
