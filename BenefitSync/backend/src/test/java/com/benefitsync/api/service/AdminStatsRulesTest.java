package com.benefitsync.api.service;

import com.benefitsync.api.dto.AdminStatsResponse;
import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.Employee;
import com.benefitsync.api.model.Enrollment;
import com.benefitsync.api.model.PlanType;
import com.benefitsync.api.repository.EmployeeRepository;
import com.benefitsync.api.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Dashboard numbers computed from a known set of enrollments, no database. */
class AdminStatsRulesTest {
    private static final BenefitPlan BASIC = plan("health-basic", "Basic Health", PlanType.HEALTH, "100.00");
    private static final BenefitPlan PREMIUM = plan("health-premium", "Premium Health", PlanType.HEALTH, "200.00");
    private static final BenefitPlan DENTAL = plan("dental-standard", "Standard Dental", PlanType.DENTAL, "0.25");
    private static final BenefitPlan VISION = plan("vision-basic", "Basic Vision", PlanType.VISION, "0.00");

    @Test
    void countsPlansPicksTheMostPopularAndAveragesCostPerDepartment() {
        Employee ana = new Employee("e1", "Ana", "A", "Engineering");
        Employee ben = new Employee("e2", "Ben", "B", "Engineering");
        Employee cy = new Employee("e3", "Cy", "C", "Sales");

        EnrollmentRepository enrollments = mock(EnrollmentRepository.class);
        EmployeeRepository employees = mock(EmployeeRepository.class);
        when(enrollments.findAllBy()).thenReturn(List.of(
                enrollment(ana, PREMIUM, "200.25"),
                enrollment(ben, PREMIUM, "200.26"),
                enrollment(cy, BASIC, "100.25")));
        when(employees.count()).thenReturn(4L);

        AdminStatsResponse stats = new AdminStatsService(enrollments, employees).getStats();

        assertThat(stats.totalEmployees()).isEqualTo(4);
        assertThat(stats.totalEnrollments()).isEqualTo(3);
        assertThat(stats.mostPopularHealthPlan()).isEqualTo("Premium Health");
        assertThat(stats.healthPlanStats()).containsExactly(
                new AdminStatsResponse.PlanStat("Basic Health", 1),
                new AdminStatsResponse.PlanStat("Premium Health", 2));
        // (200.25 + 200.26) / 2 = 200.255 -> rounded half-up to 200.26
        assertThat(stats.monthlyCostByDepartment()).containsExactly(
                new AdminStatsResponse.CostStat("Engineering", 200.26),
                new AdminStatsResponse.CostStat("Sales", 100.25));
    }

    private static Enrollment enrollment(Employee employee, BenefitPlan health, String total) {
        Enrollment enrollment = new Enrollment(employee);
        enrollment.choosePlans(health, DENTAL, VISION, new BigDecimal(total), LocalDate.of(2027, 1, 1));
        return enrollment;
    }

    private static BenefitPlan plan(String id, String name, PlanType type, String cost) {
        return new BenefitPlan(id, name, type, new BigDecimal(cost), "-", "-");
    }
}
