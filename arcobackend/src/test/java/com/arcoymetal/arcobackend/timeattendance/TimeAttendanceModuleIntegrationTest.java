package com.arcoymetal.arcobackend.timeattendance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import com.arcoymetal.arcobackend.shared.infrastructure.security.AuthenticatedUserPrincipal;
import com.arcoymetal.arcobackend.timeattendance.api.ApprovedAttendanceIncidentSnapshot;
import com.arcoymetal.arcobackend.timeattendance.api.ApprovedAttendanceProvider;
import com.arcoymetal.arcobackend.timeattendance.api.EmployeeAttendancePeriodSummary;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class TimeAttendanceModuleIntegrationTest {

    private static final String VALID_DISTRICT_ID = "AH0101";

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ApprovedAttendanceProvider approvedAttendanceProvider;

    private MockMvc mockMvc;

    private UUID adminUserId;
    private UUID managerOneUserId;
    private UUID managerTwoUserId;
    private UUID employeeId;
    private UUID terminatedEmployeeId;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        jdbcTemplate.execute("DELETE FROM attendance_incidents");
        jdbcTemplate.execute("DELETE FROM holidays");
        jdbcTemplate.execute("DELETE FROM user_roles");
        jdbcTemplate.execute("DELETE FROM users");
        jdbcTemplate.execute("DELETE FROM employment_change");
        jdbcTemplate.execute("DELETE FROM employment_period");
        jdbcTemplate.execute("DELETE FROM employee");

        adminUserId = UUID.randomUUID();
        managerOneUserId = UUID.randomUUID();
        managerTwoUserId = UUID.randomUUID();

        employeeId = insertEmployeeWithPeriod(
                "Juan", "Perez", "061234567", LocalDate.of(2025, 1, 1), null, "ACTIVE"
        );
        terminatedEmployeeId = insertEmployeeWithPeriod(
                "Carlos", "Lopez", "067654321", LocalDate.of(2025, 1, 1), LocalDate.of(2026, 3, 15), "TERMINATED"
        );
    }

    @Test
    void shouldManageHolidaysAndEnforceAdminOnlyWrites() throws Exception {
        Authentication adminAuth = auth(adminUserId, "admin@arcoymetal.com.sv", "ADMINISTRATOR");
        Authentication managerAuth = auth(managerOneUserId, "manager@arcoymetal.com.sv", "MANAGER");

        // Manager cannot create holiday -> 403
        mockMvc.perform(post("/api/v1/holidays")
                        .with(authentication(managerAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "holidayDate": "2026-05-01",
                                  "name": "Día del Trabajo",
                                  "description": "Asueto nacional"
                                }
                                """))
                .andExpect(status().isForbidden());

        // Admin creates holiday -> 201
        MvcResult createResult = mockMvc.perform(post("/api/v1/holidays")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "holidayDate": "2026-05-01",
                                  "name": "Día del Trabajo",
                                  "description": "Asueto nacional"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Día del Trabajo"))
                .andReturn();

        UUID holidayId = UUID.fromString(
                objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asString()
        );

        // Duplicate date -> 409
        mockMvc.perform(post("/api/v1/holidays")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "holidayDate": "2026-05-01",
                                  "name": "Otro asueto"
                                }
                                """))
                .andExpect(status().isConflict());

        // Manager can list holidays -> 200
        mockMvc.perform(get("/api/v1/holidays")
                        .with(authentication(managerAuth))
                        .param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(holidayId.toString()));

        // Manager cannot delete holiday -> 403
        mockMvc.perform(delete("/api/v1/holidays/" + holidayId)
                        .with(authentication(managerAuth)))
                .andExpect(status().isForbidden());

        // Admin deletes unused holiday -> 204
        mockMvc.perform(delete("/api/v1/holidays/" + holidayId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldEnforceRbacWorkflowConflictsAndExposeApprovedAttendanceApi() throws Exception {
        Authentication adminAuth = auth(adminUserId, "admin@arcoymetal.com.sv", "ADMINISTRATOR");
        Authentication manager1Auth = auth(managerOneUserId, "m1@arcoymetal.com.sv", "MANAGER");
        Authentication manager2Auth = auth(managerTwoUserId, "m2@arcoymetal.com.sv", "MANAGER");

        // 1. Admin registers May 1 holiday
        MvcResult holidayResult = mockMvc.perform(post("/api/v1/holidays")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "holidayDate": "2026-05-01",
                                  "name": "Día del Trabajo"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        UUID holidayId = UUID.fromString(
                objectMapper.readTree(holidayResult.getResponse().getContentAsString()).get("id").asString()
        );

        // 2. Manager 1 records OVERTIME on May 1 (17:00-21:00) -> PENDING, 2.00h daytime + 2.00h nighttime, holiday=true
        MvcResult otResult = mockMvc.perform(post("/api/v1/attendance-incidents")
                        .with(authentication(manager1Auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "incidentDate": "2026-05-01",
                                  "incidentType": "OVERTIME",
                                  "startTime": "17:00",
                                  "endTime": "21:00",
                                  "notes": "Cierre de proyecto"
                                }
                                """.formatted(employeeId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.daytimeOvertimeHours").value(2.00))
                .andExpect(jsonPath("$.nighttimeOvertimeHours").value(2.00))
                .andExpect(jsonPath("$.holiday").value(true))
                .andExpect(jsonPath("$.employeeFullName").value("Juan Perez"))
                .andReturn();

        UUID otId = UUID.fromString(
                objectMapper.readTree(otResult.getResponse().getContentAsString()).get("id").asString()
        );

        // 3. Manager 2 cannot edit Manager 1's PENDING record -> 403
        mockMvc.perform(put("/api/v1/attendance-incidents/" + otId)
                        .with(authentication(manager2Auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "incidentDate": "2026-05-01",
                                  "incidentType": "OVERTIME",
                                  "startTime": "17:00",
                                  "endTime": "22:00"
                                }
                                """))
                .andExpect(status().isForbidden());

        // 4. Manager 1 cannot approve -> 403
        mockMvc.perform(post("/api/v1/attendance-incidents/" + otId + "/approve")
                        .with(authentication(manager1Auth)))
                .andExpect(status().isForbidden());

        // 5. Admin approves -> APPROVED
        mockMvc.perform(post("/api/v1/attendance-incidents/" + otId + "/approve")
                        .with(authentication(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 6. Now Manager 1 cannot cancel approved record -> 403
        mockMvc.perform(post("/api/v1/attendance-incidents/" + otId + "/cancel")
                        .with(authentication(manager1Auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cancellationReason\": \"Prueba\"}"))
                .andExpect(status().isForbidden());

        // 7. Holiday cannot be deleted because it has an APPROVED incident -> 409
        mockMvc.perform(delete("/api/v1/holidays/" + holidayId)
                        .with(authentication(adminAuth)))
                .andExpect(status().isConflict());

        // 8. Admin records MEDICAL_INCAPACITY on May 4 -> auto APPROVED
        mockMvc.perform(post("/api/v1/attendance-incidents")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "incidentDate": "2026-05-04",
                                  "incidentType": "MEDICAL_INCAPACITY",
                                  "unit": "DAYS",
                                  "quantity": 1.0,
                                  "referenceDocument": "ISSS-88412"
                                }
                                """.formatted(employeeId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 9. Conflict: cannot record TARDINESS on May 4 where MEDICAL_INCAPACITY exists -> 409
        mockMvc.perform(post("/api/v1/attendance-incidents")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "incidentDate": "2026-05-04",
                                  "incidentType": "TARDINESS",
                                  "unit": "MINUTES",
                                  "quantity": 15
                                }
                                """.formatted(employeeId)))
                .andExpect(status().isConflict());

        // 10. Coverage check on terminated employee: March 10 (covered) succeeds, March 20 (after endDate) -> 409
        mockMvc.perform(post("/api/v1/attendance-incidents")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "incidentDate": "2026-03-10",
                                  "incidentType": "TARDINESS",
                                  "unit": "MINUTES",
                                  "quantity": 20
                                }
                                """.formatted(terminatedEmployeeId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(post("/api/v1/attendance-incidents")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "incidentDate": "2026-03-20",
                                  "incidentType": "TARDINESS",
                                  "unit": "MINUTES",
                                  "quantity": 20
                                }
                                """.formatted(terminatedEmployeeId)))
                .andExpect(status().isConflict());

        // 11. Public API timeattendance.api returns only APPROVED snapshots & accurate summary
        List<ApprovedAttendanceIncidentSnapshot> snapshots = approvedAttendanceProvider.findApprovedIncidents(
                employeeId, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 15)
        );
        assertThat(snapshots).hasSize(2);

        EmployeeAttendancePeriodSummary summary = approvedAttendanceProvider.summarizeApprovedPeriod(
                employeeId, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 15)
        );
        assertThat(summary.holidayDaytimeOvertimeHours()).isEqualByComparingTo(new BigDecimal("2.00"));
        assertThat(summary.holidayNighttimeOvertimeHours()).isEqualByComparingTo(new BigDecimal("2.00"));
        assertThat(summary.medicalIncapacityDays()).isEqualByComparingTo(new BigDecimal("1.00"));

        // 12. Paginated search endpoint
        MvcResult searchResult = mockMvc.perform(get("/api/v1/attendance-incidents")
                        .with(authentication(manager1Auth))
                        .param("employeeId", employeeId.toString())
                        .param("fromDate", "2026-05-01")
                        .param("toDate", "2026-05-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andReturn();

        JsonNode pageJson = objectMapper.readTree(searchResult.getResponse().getContentAsString());
        assertThat(pageJson.get("content").size()).isEqualTo(2);
    }

    @Test
    void shouldRecordDailyIncidentsForDateRangeAtomicallyAndSplitAcrossPayrollCutoffs() throws Exception {
        Authentication adminAuth = auth(adminUserId, "admin@arcoymetal.com.sv", "ADMINISTRATOR");

        // 1. Valid 4-day MEDICAL_INCAPACITY range crossing June 15 cutoff
        mockMvc.perform(post("/api/v1/attendance-incidents/range")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "startDate": "2026-06-14",
                                  "endDate": "2026-06-17",
                                  "incidentType": "MEDICAL_INCAPACITY",
                                  "referenceDocument": "ISSS-2026-9910",
                                  "notes": "Reposo post-operatorio"
                                }
                                """.formatted(employeeId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].incidentDate").value("2026-06-14"))
                .andExpect(jsonPath("$[3].incidentDate").value("2026-06-17"))
                .andExpect(jsonPath("$[0].status").value("APPROVED"));

        // Verify payroll period cutoffs see 2 days in first quincena and 2 days in second quincena
        EmployeeAttendancePeriodSummary firstHalf = approvedAttendanceProvider.summarizeApprovedPeriod(
                employeeId, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 15)
        );
        EmployeeAttendancePeriodSummary secondHalf = approvedAttendanceProvider.summarizeApprovedPeriod(
                employeeId, LocalDate.of(2026, 6, 16), LocalDate.of(2026, 6, 30)
        );
        assertThat(firstHalf.medicalIncapacityDays()).isEqualByComparingTo(new BigDecimal("2.00"));
        assertThat(secondHalf.medicalIncapacityDays()).isEqualByComparingTo(new BigDecimal("2.00"));

        // 2. Atomicity on conflict: June 12..15 overlaps June 14 -> 409 and June 12 & 13 must NOT be persisted
        mockMvc.perform(post("/api/v1/attendance-incidents/range")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "startDate": "2026-06-12",
                                  "endDate": "2026-06-15",
                                  "incidentType": "VACATION"
                                }
                                """.formatted(employeeId)))
                .andExpect(status().isConflict());

        assertThat(approvedAttendanceProvider.findApprovedIncidents(
                employeeId, LocalDate.of(2026, 6, 12), LocalDate.of(2026, 6, 13)
        )).isEmpty();

        // 3. Atomicity on employment coverage: terminatedEmployeeId ends 2026-03-15 -> range 14..16 fails & rolls back
        mockMvc.perform(post("/api/v1/attendance-incidents/range")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "startDate": "2026-03-14",
                                  "endDate": "2026-03-16",
                                  "incidentType": "VACATION"
                                }
                                """.formatted(terminatedEmployeeId)))
                .andExpect(status().isConflict());

        assertThat(approvedAttendanceProvider.findApprovedIncidents(
                terminatedEmployeeId, LocalDate.of(2026, 3, 14), LocalDate.of(2026, 3, 16)
        )).isEmpty();

        // 4. Unsupported type for range -> 400
        mockMvc.perform(post("/api/v1/attendance-incidents/range")
                        .with(authentication(adminAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "startDate": "2026-07-01",
                                  "endDate": "2026-07-02",
                                  "incidentType": "OVERTIME"
                                }
                                """.formatted(employeeId)))
                .andExpect(status().isBadRequest());
    }

    private Authentication auth(UUID userId, String email, String role) {
        AuthenticatedUserPrincipal principal = new AuthenticatedUserPrincipal(
                userId, UUID.randomUUID(), email, Set.of(role), false
        );
        return new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }

    private UUID insertEmployeeWithPeriod(
            String firstName,
            String lastName,
            String dui,
            LocalDate startDate,
            LocalDate endDate,
            String status
    ) {
        UUID empId = UUID.randomUUID();
        UUID periodId = UUID.randomUUID();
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
                dui, null, null, null, "AFP_CONFIA",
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
                status, endDate != null ? "Renuncia" : null, now, now
        );

        return empId;
    }
}
