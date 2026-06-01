package com.benefitsync.api.dto;

import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EnrollmentResponse(
        Employee employee,
        BenefitPlan healthPlan,
        BenefitPlan dentalPlan,
        BenefitPlan visionPlan,
        BigDecimal monthlyCost,
        LocalDate effectiveDate
) {
}
