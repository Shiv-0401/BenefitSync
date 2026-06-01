package com.benefitsync.api.service;

import com.benefitsync.api.dto.PlanCatalogResponse;
import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.PlanType;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanService {
    private final BenefitDataStore dataStore;

    public PlanService(BenefitDataStore dataStore) {
        this.dataStore = dataStore;
    }

    public PlanCatalogResponse getPlanCatalog() {
        return new PlanCatalogResponse(
                findByType(PlanType.HEALTH),
                findByType(PlanType.DENTAL),
                findByType(PlanType.VISION)
        );
    }

    public BenefitPlan getPlanById(String planId) {
        return dataStore.getPlans().stream()
                .filter(plan -> plan.id().equals(planId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown plan id: " + planId));
    }

    private List<BenefitPlan> findByType(PlanType type) {
        return dataStore.getPlans().stream()
                .filter(plan -> plan.type() == type)
                .toList();
    }
}
