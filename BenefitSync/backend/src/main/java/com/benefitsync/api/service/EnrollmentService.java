package com.benefitsync.api.service;

import com.benefitsync.api.dto.EnrollmentRequest;
import com.benefitsync.api.dto.EnrollmentResponse;
import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.Employee;
import com.benefitsync.api.model.Enrollment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class EnrollmentService {
    public static final String DEFAULT_EMPLOYEE_ID = "emp-1001";

    private final BenefitDataStore dataStore;
    private final PlanService planService;

    public EnrollmentService(BenefitDataStore dataStore, PlanService planService) {
        this.dataStore = dataStore;
        this.planService = planService;
    }

    public EnrollmentResponse submitEnrollment(EnrollmentRequest request) {
        Employee employee = findEmployee(request.employeeId());
        BenefitPlan healthPlan = planService.getPlanById(request.healthPlanId());
        BenefitPlan dentalPlan = planService.getPlanById(request.dentalPlanId());
        BenefitPlan visionPlan = planService.getPlanById(request.visionPlanId());
        BigDecimal monthlyCost = healthPlan.monthlyCost()
                .add(dentalPlan.monthlyCost())
                .add(visionPlan.monthlyCost());

        Enrollment enrollment = new Enrollment(
                employee.id(),
                healthPlan.id(),
                dentalPlan.id(),
                visionPlan.id(),
                monthlyCost,
                LocalDate.now().plusMonths(1).withDayOfMonth(1)
        );
        dataStore.saveEnrollment(enrollment);

        return toResponse(enrollment);
    }

    public EnrollmentResponse getCurrentEnrollment() {
        return dataStore.getEnrollments().stream()
                .filter(enrollment -> enrollment.employeeId().equals(DEFAULT_EMPLOYEE_ID))
                .findFirst()
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalStateException("No current enrollment found"));
    }

    EnrollmentResponse toResponse(Enrollment enrollment) {
        return new EnrollmentResponse(
                findEmployee(enrollment.employeeId()),
                planService.getPlanById(enrollment.healthPlanId()),
                planService.getPlanById(enrollment.dentalPlanId()),
                planService.getPlanById(enrollment.visionPlanId()),
                enrollment.monthlyCost(),
                enrollment.effectiveDate()
        );
    }

    private Employee findEmployee(String employeeId) {
        return dataStore.getEmployees().stream()
                .filter(employee -> employee.id().equals(employeeId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown employee id: " + employeeId));
    }
}
