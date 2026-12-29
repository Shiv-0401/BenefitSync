package com.benefitsync.api.service;

import com.benefitsync.api.dto.EnrollmentRequest;
import com.benefitsync.api.dto.EnrollmentResponse;
import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.Employee;
import com.benefitsync.api.model.Enrollment;
import com.benefitsync.api.model.PlanType;
import com.benefitsync.api.repository.BenefitPlanRepository;
import com.benefitsync.api.repository.EmployeeRepository;
import com.benefitsync.api.repository.EnrollmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Enrollment business rules with no Spring context and no database:
 * repositories are mocks and "today" is a fixed clock.
 */
class EnrollmentRulesTest {
    private static final Employee MAYA = new Employee("emp-1001", "Maya", "Patel", "Engineering");
    private static final List<BenefitPlan> PLANS = List.of(
            new BenefitPlan("health-family", "Family Health", PlanType.HEALTH, new BigDecimal("338.00"), "Family", "-"),
            new BenefitPlan("dental-premium", "Premium Dental", PlanType.DENTAL, new BigDecimal("41.00"), "Enhanced", "-"),
            new BenefitPlan("vision-premium", "Premium Vision", PlanType.VISION, new BigDecimal("18.00"), "Frames", "-"));

    private final BenefitPlanRepository planRepository = mock(BenefitPlanRepository.class);
    private final EmployeeRepository employeeRepository = mock(EmployeeRepository.class);
    private final EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);

    private EnrollmentService serviceAt(String isoInstant) {
        Clock clock = Clock.fixed(Instant.parse(isoInstant), ZoneOffset.UTC);
        return new EnrollmentService(enrollmentRepository, employeeRepository, new PlanService(planRepository), clock);
    }

    @BeforeEach
    void stubRepositories() {
        when(employeeRepository.findById("emp-1001")).thenReturn(Optional.of(MAYA));
        when(planRepository.findById(anyString())).thenReturn(Optional.empty());
        PLANS.forEach(plan -> when(planRepository.findById(plan.getId())).thenReturn(Optional.of(plan)));
        when(enrollmentRepository.findByEmployeeId("emp-1001")).thenReturn(Optional.empty());
        when(enrollmentRepository.saveAndFlush(any(Enrollment.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void rejectsAPlanSubmittedInTheWrongSlot() {
        // A dental plan sent as the health plan must not be accepted or priced.
        EnrollmentRequest request = new EnrollmentRequest(null, "dental-premium", "dental-premium", "vision-premium");

        assertThatThrownBy(() -> serviceAt("2026-03-15T12:00:00Z").submitEnrollment("emp-1001", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dental-premium")
                .hasMessageContaining("HEALTH");
        verify(enrollmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void monthlyCostIsTheExactSumOfTheThreePlans() {
        EnrollmentResponse response = serviceAt("2026-03-15T12:00:00Z")
                .submitEnrollment("emp-1001", new EnrollmentRequest(null, "health-family", "dental-premium", "vision-premium"));

        // 338.00 + 41.00 + 18.00, exact decimal with two places (no floating-point drift).
        assertThat(response.monthlyCost()).isEqualTo(new BigDecimal("397.00"));
    }

    @Test
    void coverageStartsOnTheFirstOfNextMonthIncludingAcrossYearEnd() {
        EnrollmentRequest request = new EnrollmentRequest(null, "health-family", "dental-premium", "vision-premium");

        assertThat(serviceAt("2026-12-15T12:00:00Z").submitEnrollment("emp-1001", request).effectiveDate())
                .isEqualTo(LocalDate.of(2027, 1, 1));
        assertThat(serviceAt("2027-01-31T23:00:00Z").submitEnrollment("emp-1001", request).effectiveDate())
                .isEqualTo(LocalDate.of(2027, 2, 1));
    }

    @Test
    void rejectsAnUnknownPlanWithoutSaving() {
        EnrollmentRequest request = new EnrollmentRequest(null, "health-gold", "dental-premium", "vision-premium");

        assertThatThrownBy(() -> serviceAt("2026-03-15T12:00:00Z").submitEnrollment("emp-1001", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown plan id: health-gold");
        verify(enrollmentRepository, never()).saveAndFlush(any());
    }
}
