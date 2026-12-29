package com.benefitsync.api.service;

import com.benefitsync.api.dto.EnrollmentRequest;
import com.benefitsync.api.dto.EnrollmentResponse;
import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.Employee;
import com.benefitsync.api.model.Enrollment;
import com.benefitsync.api.model.PlanType;
import com.benefitsync.api.repository.EmployeeRepository;
import com.benefitsync.api.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final EmployeeRepository employeeRepository;
    private final PlanService planService;
    private final Clock clock;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, EmployeeRepository employeeRepository,
                             PlanService planService, Clock clock) {
        this.enrollmentRepository = enrollmentRepository;
        this.employeeRepository = employeeRepository;
        this.planService = planService;
        this.clock = clock;
    }

    @Transactional
    public EnrollmentResponse submitEnrollment(String employeeId, EnrollmentRequest request) {
        Employee employee = findEmployee(employeeId);
        BenefitPlan healthPlan = planOfType(request.healthPlanId(), PlanType.HEALTH);
        BenefitPlan dentalPlan = planOfType(request.dentalPlanId(), PlanType.DENTAL);
        BenefitPlan visionPlan = planOfType(request.visionPlanId(), PlanType.VISION);
        BigDecimal monthlyCost = healthPlan.getMonthlyCost()
                .add(dentalPlan.getMonthlyCost())
                .add(visionPlan.getMonthlyCost());

        // Update the employee's existing row if there is one, otherwise create it.
        Enrollment enrollment = enrollmentRepository.findByEmployeeId(employee.getId())
                .orElseGet(() -> new Enrollment(employee));
        enrollment.choosePlans(healthPlan, dentalPlan, visionPlan, monthlyCost, firstOfNextMonth());

        return EnrollmentResponse.from(enrollmentRepository.saveAndFlush(enrollment));
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse getCurrentEnrollment(String employeeId) {
        return enrollmentRepository.findByEmployeeId(employeeId)
                .map(EnrollmentResponse::from)
                .orElseThrow(() -> new NotFoundException("You have no current enrollment yet."));
    }

    /** Each slot only accepts its own kind of plan (e.g. no dental plan as the health plan). */
    private BenefitPlan planOfType(String planId, PlanType expected) {
        BenefitPlan plan = planService.getPlanById(planId);
        if (plan.getType() != expected) {
            throw new IllegalArgumentException(
                    "Plan " + planId + " is a " + plan.getType() + " plan, not a " + expected + " plan.");
        }
        return plan;
    }

    private LocalDate firstOfNextMonth() {
        return LocalDate.now(clock).plusMonths(1).withDayOfMonth(1);
    }

    private Employee findEmployee(String employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown employee id: " + employeeId));
    }
}
