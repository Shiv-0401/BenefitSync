package com.benefitsync.api.service;

import com.benefitsync.api.dto.EnrollmentRequest;
import com.benefitsync.api.dto.EnrollmentResponse;
import com.benefitsync.api.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Runs against the Flyway-migrated sample data; each test is rolled back. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EnrollmentServiceTest {
    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void submitEnrollmentCalculatesAndPersistsMonthlyCost() {
        EnrollmentRequest request = new EnrollmentRequest("emp-1001", "health-family", "dental-premium", "vision-premium");

        EnrollmentResponse response = enrollmentService.submitEnrollment(request.employeeId(), request);

        assertThat(response.monthlyCost()).isEqualByComparingTo(new BigDecimal("397.00"));
        assertThat(response.healthPlan().name()).isEqualTo("Family Health");
        assertThat(enrollmentService.getCurrentEnrollment("emp-1001").healthPlan().id()).isEqualTo("health-family");
    }

    @Test
    void submitEnrollmentRejectsUnknownPlan() {
        EnrollmentRequest request = new EnrollmentRequest("emp-1001", "missing", "dental-premium", "vision-premium");

        assertThatThrownBy(() -> enrollmentService.submitEnrollment(request.employeeId(), request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown plan id");
    }

    @Test
    void reEnrollingUpdatesTheExistingRowInsteadOfAddingOne() {
        long before = enrollmentRepository.count();

        enrollmentService.submitEnrollment("emp-1001", new EnrollmentRequest(null, "health-basic", "dental-standard", "vision-basic"));
        enrollmentService.submitEnrollment("emp-1005", new EnrollmentRequest(null, "health-basic", "dental-standard", "vision-basic"));

        // emp-1001 already had a row (updated); emp-1005 had none (inserted).
        assertThat(enrollmentRepository.count()).isEqualTo(before + 1);
        assertThat(enrollmentRepository.findByEmployeeId("emp-1001").orElseThrow().getMonthlyCost())
                .isEqualByComparingTo("157.00");
    }

    @Test
    void databaseRejectsASecondCurrentEnrollmentForTheSameEmployee() {
        // Bypasses the service on purpose: the constraint itself must hold.
        assertThatThrownBy(() -> jdbcTemplate.update("""
                INSERT INTO enrollments (employee_id, health_plan_id, dental_plan_id, vision_plan_id, monthly_cost, effective_date)
                VALUES ('emp-1001', 'health-basic', 'dental-standard', 'vision-basic', 157.00, DATE '2027-01-01')
                """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
