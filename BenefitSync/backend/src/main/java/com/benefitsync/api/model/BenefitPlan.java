package com.benefitsync.api.model;

import java.math.BigDecimal;

public record BenefitPlan(
        String id,
        String name,
        PlanType type,
        BigDecimal monthlyCost,
        String coverageLevel,
        String description
) {
}
