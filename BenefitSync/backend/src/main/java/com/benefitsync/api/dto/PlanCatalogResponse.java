package com.benefitsync.api.dto;

import com.benefitsync.api.model.BenefitPlan;

import java.util.List;

public record PlanCatalogResponse(
        List<BenefitPlan> healthPlans,
        List<BenefitPlan> dentalPlans,
        List<BenefitPlan> visionPlans
) {
}
