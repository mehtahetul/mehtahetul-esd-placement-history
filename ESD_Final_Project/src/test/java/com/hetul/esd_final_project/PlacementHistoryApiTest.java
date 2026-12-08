package com.hetul.esd_final_project;

import com.hetul.esd_final_project.entity.Employee;
import com.hetul.esd_final_project.repo.EmployeeRepo;
import com.hetul.esd_final_project.security.JwtHelper;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end API tests (controller -> service -> repository -> H2 loaded with the real /database scripts).
 * Covers the normal flow, the exception flow and RBAC.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PlacementHistoryApiTest {

    private static final String ADMIN = "admin@example.com";
    private static final String OUTREACH_USER = "outreach.user@example.com";
    private static final String PASSWORD = "MT2026036";

    @Autowired
    MockMvc mvc;
    @Autowired
    JwtHelper jwtHelper;
    @Autowired
    EmployeeRepo employeeRepo;

    private String bearer(String email) {
        Employee e = employeeRepo.findByEmailIgnoreCase(email).orElseThrow();
        return "Bearer " + jwtHelper.generateToken(e);
    }

    @Nested
    class Login {
        @Test
        void adminLogsInWithPassword() throws Exception {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"" + ADMIN + "\",\"password\":\"" + PASSWORD + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token", not(emptyString())))
                    .andExpect(jsonPath("$.user.role").value("ADMIN"));
        }

        @Test
        void outreachUserLogsInWithPassword() throws Exception {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"" + OUTREACH_USER + "\",\"password\":\"" + PASSWORD + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.user.role").value("USER"))
                    .andExpect(jsonPath("$.user.department").value("Outreach"));
        }

        @Test
        void wrongPasswordIs401() throws Exception {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"" + ADMIN + "\",\"password\":\"wrong-pass\"}"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Invalid email or password"));
        }

        @Test
        void unknownEmailIs401() throws Exception {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"nobody@example.com\",\"password\":\"whatever\"}"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void nonOutreachEmployeeIs403() throws Exception {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"accounts.user@example.com\",\"password\":\"" + PASSWORD + "\"}"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message", containsString("Outreach")));
        }

        @Test
        void invalidLoginBodyIs400WithFieldErrors() throws Exception {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"not-an-email\",\"password\":\"\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.email").exists())
                    .andExpect(jsonPath("$.fieldErrors.password").exists());
        }

        @Test
        void malformedJsonIs400() throws Exception {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void meReturnsCurrentUser() throws Exception {
            mvc.perform(get("/api/v1/auth/me").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Priya Nair"));
        }
    }

    @Nested
    class Security {
        @Test
        void noTokenIs401() throws Exception {
            mvc.perform(get("/api/v1/placement-history"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message", containsString("log in")));
        }

        @Test
        void tamperedTokenIs401() throws Exception {
            mvc.perform(get("/api/v1/placement-history").header("Authorization", "Bearer abc.def.ghi"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message", containsString("Invalid authentication token")));
        }

        @Test
        void normalUserCannotUseAdminApi() throws Exception {
            mvc.perform(get("/api/v1/admin/employees").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isForbidden());
        }

        @Test
        void unknownEndpointIs404() throws Exception {
            mvc.perform(get("/api/v1/does-not-exist").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class History {
        @Test
        void allStudents() throws Exception {
            mvc.perform(get("/api/v1/placement-history").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(30)));
        }

        @Test
        void byOrganisation() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("organisationId", "1")
                            .header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[*].organisation", everyItem(is("Google"))));
        }

        @Test
        void byYearAndUnplaced() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("year", "2025").param("status", "unplaced")
                            .header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[*].status", everyItem(is("UNPLACED"))));
        }

        @Test
        void byDomainAndPlaced() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("domainId", "3").param("status", "PLACED")
                            .header("Authorization", bearer(ADMIN)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(4)));
        }

        @Test
        void bySpecialisation() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("specialisationId", "4")
                            .header("Authorization", bearer(ADMIN)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(3)));
        }

        @Test
        void bySearchText() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("search", "VERMA")
                            .header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].rollNumber").value("MT2021005"));
        }

        @Test
        void noMatchesIsEmptyListNotError() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("organisationId", "11")
                            .header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void invalidStatusIs400() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("status", "MAYBE")
                            .header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("Allowed values")));
        }

        @Test
        void nonNumericYearIs400() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("year", "abc")
                            .header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("year")));
        }

        @Test
        void outOfRangeYearIs400() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("year", "1800")
                            .header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void unknownOrganisationFilterIs404() throws Exception {
            mvc.perform(get("/api/v1/placement-history").param("organisationId", "999")
                            .header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Organisation with id 999 not found"));
        }

        @Test
        void filterOptions() throws Exception {
            mvc.perform(get("/api/v1/placement-history/filters").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.organisations", hasSize(12)))
                    .andExpect(jsonPath("$.years", contains(2025, 2024, 2023, 2022, 2021)))
                    .andExpect(jsonPath("$.domains", hasSize(8)))
                    .andExpect(jsonPath("$.specialisations", hasSize(6)));
        }
    }

    @Nested
    class OrganisationDetails {
        @Test
        void googleHistoryAndCurrentAlumni() throws Exception {
            mvc.perform(get("/api/v1/organisations/1").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Google"))
                    .andExpect(jsonPath("$.totalSelected").value(2))
                    .andExpect(jsonPath("$.placements", hasSize(2)))
                    .andExpect(jsonPath("$.placementHistory", hasSize(5)))
                    .andExpect(jsonPath("$.currentAlumni", hasSize(3)))
                    .andExpect(jsonPath("$.currentAlumni[*].name",
                            containsInAnyOrder("Arjun Rao", "Meera Pillai", "Rahul Verma")));
        }

        @Test
        void alumniWhoLeftAreNotShown() throws Exception {
            // Arjun left Amazon in 2023, only Kavya presently works there
            mvc.perform(get("/api/v1/organisations/3").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.currentAlumni", hasSize(1)))
                    .andExpect(jsonPath("$.currentAlumni[0].name").value("Kavya Menon"));
        }

        @Test
        void driveWithNoSelections() throws Exception {
            mvc.perform(get("/api/v1/organisations/12").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalSelected").value(0))
                    .andExpect(jsonPath("$.placements[0].applicants").value(3))
                    .andExpect(jsonPath("$.placements[0].selected").value(0))
                    .andExpect(jsonPath("$.currentAlumni", hasSize(0)));
        }

        @Test
        void unknownOrganisationIs404() throws Exception {
            mvc.perform(get("/api/v1/organisations/999").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isNotFound());
        }

        @Test
        void nonNumericIdIs400() throws Exception {
            mvc.perform(get("/api/v1/organisations/google").header("Authorization", bearer(OUTREACH_USER)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class AdminEmployees {
        private static final String NEW_EMPLOYEE = """
                {"firstName":"Kiran","lastName":"Shetty","email":"kiran.shetty@example.com",
                 "title":"Placement Coordinator","departmentId":1,"role":"USER","password":"secret123"}
                """;

        @Test
        void listEmployees() throws Exception {
            mvc.perform(get("/api/v1/admin/employees").header("Authorization", bearer(ADMIN)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(3)));
        }

        @Test
        void createEmployeeThenDuplicateIs409() throws Exception {
            mvc.perform(post("/api/v1/admin/employees").header("Authorization", bearer(ADMIN))
                            .contentType(MediaType.APPLICATION_JSON).content(NEW_EMPLOYEE))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.department").value("Outreach"))
                    .andExpect(jsonPath("$.passwordSet").value(true));

            mvc.perform(post("/api/v1/admin/employees").header("Authorization", bearer(ADMIN))
                            .contentType(MediaType.APPLICATION_JSON).content(NEW_EMPLOYEE))
                    .andExpect(status().isConflict());
        }

        @Test
        void invalidEmployeeIs400() throws Exception {
            mvc.perform(post("/api/v1/admin/employees").header("Authorization", bearer(ADMIN))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"firstName\":\"\",\"email\":\"bad\",\"departmentId\":null,\"role\":\"USER\",\"password\":\"123\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                    .andExpect(jsonPath("$.fieldErrors.email").exists())
                    .andExpect(jsonPath("$.fieldErrors.departmentId").exists())
                    .andExpect(jsonPath("$.fieldErrors.password").exists());
        }

        @Test
        void invalidRoleIs400() throws Exception {
            mvc.perform(post("/api/v1/admin/employees").header("Authorization", bearer(ADMIN))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(NEW_EMPLOYEE.replace("\"USER\"", "\"SUPERUSER\"")))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void unknownDepartmentIs404() throws Exception {
            mvc.perform(post("/api/v1/admin/employees").header("Authorization", bearer(ADMIN))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(NEW_EMPLOYEE.replace("\"departmentId\":1", "\"departmentId\":99")))
                    .andExpect(status().isNotFound());
        }

        @Test
        void updateRoleTakesEffectImmediately() throws Exception {
            String outreachToken = bearer(OUTREACH_USER);
            mvc.perform(put("/api/v1/admin/employees/2").header("Authorization", bearer(ADMIN))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"firstName\":\"Priya\",\"lastName\":\"Nair\",\"email\":\"" + OUTREACH_USER
                                    + "\",\"title\":\"Placement Officer\",\"departmentId\":1,\"role\":\"ADMIN\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.role").value("ADMIN"))
                    .andExpect(jsonPath("$.passwordSet").value(true));

            // the same (old) token now has admin rights because the role is read from the DB
            mvc.perform(get("/api/v1/admin/employees").header("Authorization", outreachToken))
                    .andExpect(status().isOk());
        }

        @Test
        void adminCannotDemoteSelf() throws Exception {
            mvc.perform(put("/api/v1/admin/employees/1").header("Authorization", bearer(ADMIN))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"firstName\":\"System\",\"email\":\"" + ADMIN + "\",\"departmentId\":2,\"role\":\"USER\"}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void adminCannotDeleteSelf() throws Exception {
            mvc.perform(delete("/api/v1/admin/employees/1").header("Authorization", bearer(ADMIN)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("You cannot delete your own account"));
        }

        @Test
        void deletedEmployeeLosesAccess() throws Exception {
            String accountsToken = bearer(OUTREACH_USER);
            mvc.perform(delete("/api/v1/admin/employees/2").header("Authorization", bearer(ADMIN)))
                    .andExpect(status().isNoContent());
            mvc.perform(get("/api/v1/placement-history").header("Authorization", accountsToken))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message", containsString("no longer exists")));
        }

        @Test
        void deleteUnknownIs404() throws Exception {
            mvc.perform(delete("/api/v1/admin/employees/999").header("Authorization", bearer(ADMIN)))
                    .andExpect(status().isNotFound());
        }

        @Test
        void listDepartments() throws Exception {
            mvc.perform(get("/api/v1/admin/departments").header("Authorization", bearer(ADMIN)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(4)));
        }
    }
}
