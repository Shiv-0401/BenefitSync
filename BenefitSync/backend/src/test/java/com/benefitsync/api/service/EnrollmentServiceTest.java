package com.benefitsync.api.service;

import com.benefitsync.api.dto.EnrollmentRequest;
import com.benefitsync.api.dto.EnrollmentResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnrollmentServiceTest {
    private final BenefitDataStore dataStore = new BenefitDataStore();
    private final PlanService planService = new PlanService(dataStore);
    private final EnrollmentService enrollmentService = new EnrollmentService(dataStore, planService);

    @Test
    void submitEnrollmentCalculatesAndPersistsMonthlyCost() {
        EnrollmentRequest request = new EnrollmentRequest("emp-1001", "health-family", "dental-premium", "vision-premium");

        EnrollmentResponse response = enrollmentService.submitEnrollment(request);

        assertThat(response.monthlyCost()).isEqualByComparingTo(new BigDecimal("397.00"));
        assertThat(response.healthPlan().name()).isEqualTo("Family Health");
        assertThat(enrollmentService.getCurrentEnrollment().healthPlan().id()).isEqualTo("health-family");
    }

    @Test
    void submitEnrollmentRejectsUnknownPlan() {
        EnrollmentRequest request = new EnrollmentRequest("emp-1001", "missing", "dental-premium", "vision-premium");

        assertThatThrownBy(() -> enrollmentService.submitEnrollment(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown plan id");
    }
}
