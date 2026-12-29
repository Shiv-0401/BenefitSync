package com.benefitsync.api.dto;

import com.benefitsync.api.model.Enrollment;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EnrollmentResponse(
        EmployeeDto employee,
        PlanDto healthPlan,
        PlanDto dentalPlan,
        PlanDto visionPlan,
        BigDecimal monthlyCost,
        LocalDate effectiveDate
) {
    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(
                EmployeeDto.from(enrollment.getEmployee()),
                PlanDto.from(enrollment.getHealthPlan()),
                PlanDto.from(enrollment.getDentalPlan()),
                PlanDto.from(enrollment.getVisionPlan()),
                enrollment.getMonthlyCost(),
                enrollment.getEffectiveDate()
        );
    }
}
