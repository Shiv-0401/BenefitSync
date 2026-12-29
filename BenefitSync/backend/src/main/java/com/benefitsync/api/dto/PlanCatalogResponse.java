package com.benefitsync.api.dto;

import java.util.List;

public record PlanCatalogResponse(
        List<PlanDto> healthPlans,
        List<PlanDto> dentalPlans,
        List<PlanDto> visionPlans
) {
}
