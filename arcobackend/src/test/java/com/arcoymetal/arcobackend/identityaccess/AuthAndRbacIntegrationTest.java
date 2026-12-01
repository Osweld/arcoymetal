package com.arcoymetal.arcobackend.identityaccess;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;
import java.util.UUID;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.arcoymetal.arcobackend.TestcontainersConfiguration;
import com.arcoymetal.arcobackend.identityaccess.internal.application.command.BootstrapAdministratorCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.command.CreateUserCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.BootstrapAdministratorResult;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.ResetUserPasswordResult;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.BootstrapAdministratorUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.CreateUserUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.RecoverAdministratorUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.Role;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class AuthAndRbacIntegrationTest {

    private static final String VALID_DISTRICT_ID = "AH0101";

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CreateUserUseCase createUserUseCase;

    @Autowired
    private RecoverAdministratorUseCase recoverAdministratorUseCase;

    @Autowired
    private BootstrapAdministratorUseCase bootstrapAdministratorUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
        jdbcTemplate.execute("DELETE FROM user_roles");
        jdbcTemplate.execute("DELETE FROM users");
        jdbcTemplate.execute("DELETE FROM employment_change");
        jdbcTemplate.execute("DELETE FROM employment_period");
        jdbcTemplate.execute("DELETE FROM employee");
    }

    @Test
    void shouldAuthenticateWithJwtAndHttpOnlyCookieEnforceRbacAndPopulateAuditor() throws Exception {
        UUID adminEmpId = insertEmployeeDirectly("admin.emp@arcoymetal.com.sv", "061111111");
        UUID managerEmpId = insertEmployeeDirectly("manager.emp@arcoymetal.com.sv", "062222222");

        UUID adminUserId = createActiveReadyUser(
                "AdminPass123!", "admin@arcoymetal.com.sv", adminEmpId, Set.of(Role.ADMINISTRATOR)
        );
        createActiveReadyUser(
                "ManagerPass123!", "manager@arcoymetal.com.sv", managerEmpId, Set.of(Role.MANAGER)
        );

        // 1. Unauthenticated access to protected endpoints -> 401 Unauthorized
        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());

        // 2. Login as MANAGER -> 200 OK + HttpOnly Refresh Cookie
        MvcResult managerLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "manager@arcoymetal.com.sv",
                                  "password": "ManagerPass123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, Matchers.containsString("HttpOnly")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, Matchers.containsString("Path=/api/v1/auth")))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("manager@arcoymetal.com.sv"))
                .andReturn();

        String managerToken = extractField(managerLogin, "accessToken");
        Cookie managerRefreshCookie = managerLogin.getResponse().getCookie("arco_refresh_token");
        assertThat(managerRefreshCookie).isNotNull();

        // 3. MANAGER can read /api/v1/auth/me and /api/v1/employees, but gets 403 on write employee endpoints & /api/v1/users/**
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("manager@arcoymetal.com.sv"));

        mockMvc.perform(get("/api/v1/employees")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/employees")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Blocked",
                                  "lastName": "Write",
                                  "email": "blocked@arcoymetal.com.sv",
                                  "phoneNumber": "71234567",
                                  "gender": "MALE",
                                  "birthDate": "1990-01-15",
                                  "addressLine": "Calle 1",
                                  "districtId": "%s",
                                  "dui": "06999999-9",
                                  "pensionFundInstitution": "AFP_CONFIA"
                                }
                                """.formatted(VALID_DISTRICT_ID)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/v1/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // 4. Login as ADMINISTRATOR -> can access /api/v1/users and JpaAuditingConfig populates created_by
        MvcResult adminLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "admin@arcoymetal.com.sv",
                                  "password": "AdminPass123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String adminToken = extractField(adminLogin, "accessToken");

        mockMvc.perform(get("/api/v1/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        MvcResult createdEmployee = mockMvc.perform(post("/api/v1/employees")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Audited",
                                  "lastName": "Employee",
                                  "email": "audited@arcoymetal.com.sv",
                                  "phoneNumber": "71234567",
                                  "gender": "MALE",
                                  "birthDate": "1990-01-15",
                                  "addressLine": "Calle Principal #10",
                                  "districtId": "%s",
                                  "dui": "06333333-3",
                                  "pensionFundInstitution": "AFP_CONFIA"
                                }
                                """.formatted(VALID_DISTRICT_ID)))
                .andExpect(status().isCreated())
                .andReturn();

        UUID auditedEmployeeId = UUID.fromString(extractField(createdEmployee, "employeeId"));
        UUID createdBy = jdbcTemplate.queryForObject(
                "SELECT created_by FROM employee WHERE id = ?",
                UUID.class,
                auditedEmployeeId
        );
        assertThat(createdBy).isEqualTo(adminUserId);

        // 5. Refresh works with valid cookie
        MvcResult refreshed = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(managerRefreshCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        Cookie refreshedCookie = refreshed.getResponse().getCookie("arco_refresh_token");
        assertThat(refreshedCookie).isNotNull();

        // 6. Logout WITHOUT Authorization header (using only refresh cookie) revokes token_version and clears cookie
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(refreshedCookie))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, Matchers.containsString("Max-Age=0")));

        // Previously issued access token is immediately rejected (401) because tokenVersion changed
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isUnauthorized());

        // Reusing old refresh cookie after logout -> 401 Unauthorized AND clears cookie
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(refreshedCookie))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, Matchers.containsString("Max-Age=0")));
    }

    @Test
    void shouldLockUserAfterFiveFailedLoginAttemptsWithGenericErrorAndUnlockViaAdmin() throws Exception {
        UUID adminEmpId = insertEmployeeDirectly("admin.lock@arcoymetal.com.sv", "071111111");
        UUID targetEmpId = insertEmployeeDirectly("target.lock@arcoymetal.com.sv", "072222222");

        createActiveReadyUser(
                "AdminPass123!", "admin.lock@arcoymetal.com.sv", adminEmpId, Set.of(Role.ADMINISTRATOR)
        );
        UUID targetUserId = createActiveReadyUser(
                "CorrectPass123!", "target.lock@arcoymetal.com.sv", targetEmpId, Set.of(Role.MANAGER)
        );

        // Non-existent email returns same generic 401 message
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "nonexistent@arcoymetal.com.sv",
                                  "password": "WrongPassword1!"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales inválidas."));

        // 5 consecutive wrong passwords lock the account
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "email": "target.lock@arcoymetal.com.sv",
                                      "password": "WrongPassword1!"
                                    }
                                    """))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Credenciales inválidas."));
        }

        String statusInDb = jdbcTemplate.queryForObject(
                "SELECT status FROM users WHERE id = ?",
                String.class,
                targetUserId
        );
        assertThat(statusInDb).isEqualTo("LOCKED");

        // Next attempt even with correct password is rejected with 403 Forbidden
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "target.lock@arcoymetal.com.sv",
                                  "password": "CorrectPass123!"
                                }
                                """))
                .andExpect(status().isForbidden());

        // Admin unlocks account -> failed_login_attempts resets and user can login again
        MvcResult adminLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "admin.lock@arcoymetal.com.sv",
                                  "password": "AdminPass123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String adminToken = extractField(adminLogin, "accessToken");

        mockMvc.perform(put("/api/v1/users/{id}", targetUserId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "target.lock@arcoymetal.com.sv",
                                  "roles": ["MANAGER"],
                                  "status": "ACTIVE"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "target.lock@arcoymetal.com.sv",
                                  "password": "CorrectPass123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void shouldCascadeEmployeeTerminationToDisableLinkedUserAndBlockSelfTerminationAndSelfDeactivation() throws Exception {
        UUID adminEmpId = insertEmployeeDirectly("admin.self@arcoymetal.com.sv", "081111111");
        UUID managerEmpId = insertEmployeeDirectly("manager.term@arcoymetal.com.sv", "082222222");

        UUID adminUserId = createActiveReadyUser(
                "AdminPass123!", "admin.self@arcoymetal.com.sv", adminEmpId, Set.of(Role.ADMINISTRATOR)
        );
        UUID managerUserId = createActiveReadyUser(
                "ManagerPass123!", "manager.term@arcoymetal.com.sv", managerEmpId, Set.of(Role.MANAGER)
        );

        // Login as admin and manager
        String adminToken = extractField(
                mockMvc.perform(post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "email": "admin.self@arcoymetal.com.sv",
                                          "password": "AdminPass123!"
                                        }
                                        """))
                        .andExpect(status().isOk())
                        .andReturn(),
                "accessToken"
        );

        MvcResult managerLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "manager.term@arcoymetal.com.sv",
                                  "password": "ManagerPass123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        Cookie managerCookie = managerLogin.getResponse().getCookie("arco_refresh_token");
        assertThat(managerCookie).isNotNull();

        // Open active periods for both admin and manager
        UUID adminPeriodId = UUID.fromString(extractField(
                mockMvc.perform(post("/api/v1/employment-periods")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "employeeId": "%s",
                                          "startDate": "2026-01-01",
                                          "jobTitle": "Director",
                                          "contractType": "FULL_TIME",
                                          "baseSalary": 1500.00
                                        }
                                        """.formatted(adminEmpId)))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "employmentPeriodId"
        ));

        UUID managerPeriodId = UUID.fromString(extractField(
                mockMvc.perform(post("/api/v1/employment-periods")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "employeeId": "%s",
                                          "startDate": "2026-01-01",
                                          "jobTitle": "Supervisor",
                                          "contractType": "FULL_TIME",
                                          "baseSalary": 950.00
                                        }
                                        """.formatted(managerEmpId)))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "employmentPeriodId"
        ));

        // 1. Admin CANNOT terminate their own employment period -> 409 Conflict
        mockMvc.perform(post("/api/v1/employment-periods/{id}/terminate", adminPeriodId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "endDate": "2026-06-01",
                                  "terminationReason": "RESIGNATION"
                                }
                                """))
                .andExpect(status().isConflict());

        // 2. Admin CANNOT deactivate their own user account -> 409 Conflict
        mockMvc.perform(put("/api/v1/users/{id}", adminUserId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "admin.self@arcoymetal.com.sv",
                                  "roles": ["ADMINISTRATOR"],
                                  "status": "DISABLED"
                                }
                                """))
                .andExpect(status().isConflict());

        // 3. Terminating manager's employment period automatically disables their user account & revokes refresh token
        mockMvc.perform(post("/api/v1/employment-periods/{id}/terminate", managerPeriodId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "endDate": "2026-06-01",
                                  "terminationReason": "RESIGNATION"
                                }
                                """))
                .andExpect(status().isOk());

        String managerStatus = jdbcTemplate.queryForObject(
                "SELECT status FROM users WHERE id = ?",
                String.class,
                managerUserId
        );
        assertThat(managerStatus).isEqualTo("DISABLED");

        mockMvc.perform(post("/api/v1/auth/refresh").cookie(managerCookie))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldResetPasswordEnforceMandatoryChangeAndRecoverAdministratorOffline() throws Exception {
        UUID adminEmpId = insertEmployeeDirectly("admin.pwd@arcoymetal.com.sv", "091111111");
        UUID managerEmpId = insertEmployeeDirectly("manager.pwd@arcoymetal.com.sv", "092222222");

        UUID adminUserId = createActiveReadyUser(
                "AdminPass123!", "admin.pwd@arcoymetal.com.sv", adminEmpId, Set.of(Role.ADMINISTRATOR)
        );
        UUID managerUserId = createActiveReadyUser(
                "ManagerPass123!", "manager.pwd@arcoymetal.com.sv", managerEmpId, Set.of(Role.MANAGER)
        );

        String adminToken = extractField(
                mockMvc.perform(post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "email": "admin.pwd@arcoymetal.com.sv",
                                          "password": "AdminPass123!"
                                        }
                                        """))
                        .andExpect(status().isOk())
                        .andReturn(),
                "accessToken"
        );

        MvcResult managerLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "manager.pwd@arcoymetal.com.sv",
                                  "password": "ManagerPass123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String managerToken = extractField(managerLogin, "accessToken");
        Cookie oldManagerCookie = managerLogin.getResponse().getCookie("arco_refresh_token");

        // 1. MANAGER cannot reset passwords -> 403 Forbidden
        mockMvc.perform(post("/api/v1/users/{id}/reset-password", adminUserId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isForbidden());

        // 2. ADMINISTRATOR cannot self-reset via admin endpoint -> 409 Conflict
        mockMvc.perform(post("/api/v1/users/{id}/reset-password", adminUserId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isConflict());

        // 3. ADMINISTRATOR resets MANAGER password -> 200 OK with temporaryPassword and revokes old refresh cookie
        MvcResult resetResult = mockMvc.perform(post("/api/v1/users/{id}/reset-password", managerUserId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temporaryPassword").isNotEmpty())
                .andExpect(jsonPath("$.mustChangePassword").value(true))
                .andReturn();
        String tempPassword = extractField(resetResult, "temporaryPassword");

        mockMvc.perform(post("/api/v1/auth/refresh").cookie(oldManagerCookie))
                .andExpect(status().isUnauthorized());

        // 4. MANAGER logs in with temporaryPassword -> mustChangePassword=true blocks operational endpoints (403)
        MvcResult tempLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "manager.pwd@arcoymetal.com.sv",
                                  "password": "%s"
                                }
                                """.formatted(tempPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.mustChangePassword").value(true))
                .andReturn();
        String tempAccessToken = extractField(tempLogin, "accessToken");

        mockMvc.perform(get("/api/v1/employees")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempAccessToken))
                .andExpect(status().isForbidden());

        // /api/v1/auth/login remains accessible even when a Bearer token with mustChangePassword=true is sent
        mockMvc.perform(post("/api/v1/auth/login")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "admin.pwd@arcoymetal.com.sv",
                                  "password": "AdminPass123!"
                                }
                                """))
                .andExpect(status().isOk());

        // 5. Wrong current password -> 400; same password -> 400; valid new password -> 200 & clears mustChangePassword
        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "WrongPassword1!",
                                  "newPassword": "NewSecurePass9!"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "%s",
                                  "newPassword": "%s"
                                }
                                """.formatted(tempPassword, tempPassword)))
                .andExpect(status().isBadRequest());

        MvcResult changedResult = mockMvc.perform(post("/api/v1/auth/change-password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "%s",
                                  "newPassword": "NewSecurePass9!"
                                }
                                """.formatted(tempPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.mustChangePassword").value(false))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        String freshAccessToken = extractField(changedResult, "accessToken");

        // Operational endpoint now allowed again
        mockMvc.perform(get("/api/v1/employees")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + freshAccessToken))
                .andExpect(status().isOk());

        // 6. Offline admin recovery promotes & reactivates a locked non-admin user
        jdbcTemplate.update("UPDATE users SET status = 'LOCKED' WHERE id = ?", managerUserId);
        ResetUserPasswordResult recovered =
                recoverAdministratorUseCase.recoverAdministratorByEmail("manager.pwd@arcoymetal.com.sv");
        assertThat(recovered.mustChangePassword()).isTrue();
        assertThat(recovered.temporaryPassword()).hasSize(12);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "manager.pwd@arcoymetal.com.sv",
                                  "password": "%s"
                                }
                                """.formatted(recovered.temporaryPassword())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.mustChangePassword").value(true))
                .andExpect(jsonPath("$.user.roles", Matchers.hasItem("ADMINISTRATOR")));
    }

    @Test
    void shouldBootstrapAdminIdempotentlyAndRequirePasswordChangeForAdminCreatedUsers() throws Exception {
        // 1. Bootstrap on clean DB creates employee + active ADMINISTRATOR with mustChangePassword=true
        BootstrapAdministratorResult firstRun = bootstrapAdministratorUseCase.bootstrapIfNoActiveAdministrator(
                new BootstrapAdministratorCommand(
                        "root.admin@arcoymetal.com.sv",
                        "Admin",
                        "Inicial",
                        "000000001",
                        "70000000",
                        "SA3402"
                )
        );
        assertThat(firstRun.created()).isTrue();
        assertThat(firstRun.temporaryPassword()).isNotBlank();

        // 2. Second run is idempotent and skips creation
        BootstrapAdministratorResult secondRun = bootstrapAdministratorUseCase.bootstrapIfNoActiveAdministrator(
                new BootstrapAdministratorCommand(
                        "other.admin@arcoymetal.com.sv",
                        "Otro",
                        "Admin",
                        "000000002",
                        "70000001",
                        "SA3402"
                )
        );
        assertThat(secondRun.created()).isFalse();

        // 3. Bootstrapped admin logs in -> mustChangePassword=true, changes password -> gains full access
        String tempToken = extractField(
                mockMvc.perform(post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "email": "root.admin@arcoymetal.com.sv",
                                          "password": "%s"
                                        }
                                        """.formatted(firstRun.temporaryPassword())))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.user.mustChangePassword").value(true))
                        .andReturn(),
                "accessToken"
        );

        String adminToken = extractField(
                mockMvc.perform(post("/api/v1/auth/change-password")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tempToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "currentPassword": "%s",
                                          "newPassword": "RootAdminNew99!"
                                        }
                                        """.formatted(firstRun.temporaryPassword())))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.user.mustChangePassword").value(false))
                        .andReturn(),
                "accessToken"
        );

        // 4. Creating a user via POST /api/v1/users enforces unified password policy (8-64, letter + digit)
        UUID newEmpId = insertEmployeeDirectly("new.mgr@arcoymetal.com.sv", "095555555");
        mockMvc.perform(post("/api/v1/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "password": "onlyletters",
                                  "email": "new.mgr@arcoymetal.com.sv",
                                  "employeeId": "%s",
                                  "roles": ["MANAGER"]
                                }
                                """.formatted(newEmpId)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "password": "InitialUser99!",
                                  "email": "new.mgr@arcoymetal.com.sv",
                                  "employeeId": "%s",
                                  "roles": ["MANAGER"]
                                }
                                """.formatted(newEmpId)))
                .andExpect(status().isCreated());

        // 5. Newly created user must change password on first login
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "new.mgr@arcoymetal.com.sv",
                                  "password": "InitialUser99!"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.mustChangePassword").value(true));
    }

    private UUID createActiveReadyUser(String password, String email, UUID employeeId, Set<Role> roles) {
        UUID userId = createUserUseCase.createUser(new CreateUserCommand(password, email, employeeId, roles)).value();
        jdbcTemplate.update("UPDATE users SET must_change_password = false WHERE id = ?", userId);
        return userId;
    }

    private UUID insertEmployeeDirectly(String email, String dui) {
        UUID employeeId = UUID.randomUUID();
        jdbcTemplate.update(
                """
                INSERT INTO employee (
                    id, first_name, last_name, email, phone_number, gender, birth_date,
                    address_line, district_id, dui, pension_fund_institution, created_at, updated_at
                ) VALUES (?, 'Test', 'User', ?, '71234567', 'MALE', DATE '1992-01-01',
                          'Calle 1', ?, ?, 'AFP_CONFIA', NOW(), NOW())
                """,
                employeeId, email, VALID_DISTRICT_ID, dui
        );
        return employeeId;
    }

    private String extractField(MvcResult result, String field) throws Exception {
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get(field).asString();
    }
}
