package com.benefitsync.api.api;

import com.benefitsync.api.repository.EnrollmentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EnrollmentApiTest extends ApiTestSupport {
    private static final String FAMILY = """
            {"healthPlanId":"health-family","dentalPlanId":"dental-premium","visionPlanId":"vision-premium"}""";
    private static final String BASIC = """
            {"healthPlanId":"health-basic","dentalPlanId":"dental-standard","visionPlanId":"vision-basic"}""";

    @Autowired
    private EnrollmentRepository enrollments;

    @Test
    void eachRoleIsKeptToItsOwnRoutes() throws Exception {
        String maya = tokenFor("test.maya");
        String admin = tokenFor("test.admin");

        getAs(maya, "/api/admin/stats")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You do not have access to this resource."));
        getAs(admin, "/api/enrollment/current").andExpect(status().isForbidden());
        postAs(admin, "/api/enrollment", BASIC).andExpect(status().isForbidden());
    }

    @Test
    void adminCanLoadTheDashboard() throws Exception {
        getAs(tokenFor("test.admin"), "/api/admin/stats")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEmployees").value(5))
                .andExpect(jsonPath("$.totalEnrollments").value(4))
                .andExpect(jsonPath("$.mostPopularHealthPlan").value("Premium Health"))
                .andExpect(jsonPath("$.monthlyCostByDepartment.length()").value(4));
    }

    @Test
    void employeesOnlySeeTheirOwnEnrollment() throws Exception {
        JsonNode maya = currentEnrollmentOf(tokenFor("test.maya"));
        JsonNode jordan = currentEnrollmentOf(tokenFor("test.jordan"));

        assertThat(maya.at("/employee/id").asText()).isEqualTo("emp-1001");
        assertThat(maya.at("/healthPlan/id").asText()).isEqualTo("health-premium");
        assertThat(jordan.at("/employee/id").asText()).isEqualTo("emp-1002");
        assertThat(jordan.at("/healthPlan/id").asText()).isEqualTo("health-basic");
    }

    @Test
    void sendingSomeoneElsesEmployeeIdChangesNobodysEnrollment() throws Exception {
        String maya = tokenFor("test.maya");
        String jordan = tokenFor("test.jordan");
        JsonNode jordanBefore = currentEnrollmentOf(jordan);
        JsonNode mayaBefore = currentEnrollmentOf(maya);
        long rowsBefore = enrollments.count();

        postAs(maya, "/api/enrollment", FAMILY.replace("{", "{\"employeeId\":\"emp-1002\","))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You can only change your own enrollment."));

        assertThat(currentEnrollmentOf(jordan)).isEqualTo(jordanBefore);
        assertThat(currentEnrollmentOf(maya)).isEqualTo(mayaBefore);
        assertThat(enrollments.count()).isEqualTo(rowsBefore);
    }

    @Test
    void badInputIsRejectedWith400AndSavesNothing() throws Exception {
        String maya = tokenFor("test.maya");
        JsonNode before = currentEnrollmentOf(maya);

        postAs(maya, "/api/enrollment", BASIC.replace("\"health-basic\"", "\"\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Missing or invalid fields: healthPlanId"));
        postAs(maya, "/api/enrollment", BASIC.replace("health-basic", "dental-premium"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Plan dental-premium is a DENTAL plan, not a HEALTH plan."));
        postAs(maya, "/api/enrollment", BASIC.replace("vision-basic", "vision-gold"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unknown plan id: vision-gold"));
        postAs(maya, "/api/enrollment", "{not json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or is not valid JSON."));

        assertThat(currentEnrollmentOf(maya)).isEqualTo(before);
    }

    @Test
    void firstEnrollmentInsertsAndReEnrollingUpdatesTheSameRow() throws Exception {
        String noah = tokenFor("test.noah");
        long rowsBefore = enrollments.count();

        getAs(noah, "/api/enrollment/current").andExpect(status().isNotFound());

        postAs(noah, "/api/enrollment", FAMILY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employee.id").value("emp-1005"))
                .andExpect(jsonPath("$.monthlyCost").value(397.00));
        assertThat(enrollments.count()).isEqualTo(rowsBefore + 1);

        postAs(noah, "/api/enrollment", BASIC).andExpect(status().isOk());
        assertThat(enrollments.count()).isEqualTo(rowsBefore + 1);
        assertThat(currentEnrollmentOf(noah).at("/healthPlan/id").asText()).isEqualTo("health-basic");
    }
}
