package com.benefitsync.api.service;

import com.benefitsync.api.dto.EnrollmentRequest;
import com.benefitsync.api.dto.EnrollmentResponse;
import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.Employee;
import com.benefitsync.api.model.Enrollment;
import com.benefitsync.api.repository.EmployeeRepository;
import com.benefitsync.api.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

@Service
public class EnrollmentService {
    // Until login exists (Phase 2), "current" means this sample employee.
    public static final String DEFAULT_EMPLOYEE_ID = "emp-1001";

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
    public EnrollmentResponse submitEnrollment(EnrollmentRequest request) {
        Employee employee = findEmployee(request.employeeId());
        BenefitPlan healthPlan = planService.getPlanById(request.healthPlanId());
        BenefitPlan dentalPlan = planService.getPlanById(request.dentalPlanId());
        BenefitPlan visionPlan = planService.getPlanById(request.visionPlanId());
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
    public EnrollmentResponse getCurrentEnrollment() {
        return enrollmentRepository.findByEmployeeId(DEFAULT_EMPLOYEE_ID)
                .map(EnrollmentResponse::from)
                .orElseThrow(() -> new IllegalStateException("No current enrollment found"));
    }

    private LocalDate firstOfNextMonth() {
        return LocalDate.now(clock).plusMonths(1).withDayOfMonth(1);
    }

    private Employee findEmployee(String employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown employee id: " + employeeId));
    }
}
