package com.benefitsync.api.dto;

import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.PlanType;

import java.math.BigDecimal;

/** API shape of a plan (same JSON fields as before the move to JPA). */
public record PlanDto(
        String id,
        String name,
        PlanType type,
        BigDecimal monthlyCost,
        String coverageLevel,
        String description
) {
    public static PlanDto from(BenefitPlan plan) {
        return new PlanDto(plan.getId(), plan.getName(), plan.getType(), plan.getMonthlyCost(),
                plan.getCoverageLevel(), plan.getDescription());
    }
}
