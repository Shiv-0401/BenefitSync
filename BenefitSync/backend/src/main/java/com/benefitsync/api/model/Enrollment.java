package com.benefitsync.api.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Enrollment(
        String employeeId,
        String healthPlanId,
        String dentalPlanId,
        String visionPlanId,
        BigDecimal monthlyCost,
        LocalDate effectiveDate
) {
}
