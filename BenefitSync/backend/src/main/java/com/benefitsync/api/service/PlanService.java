package com.benefitsync.api.service;

import com.benefitsync.api.dto.PlanCatalogResponse;
import com.benefitsync.api.dto.PlanDto;
import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.PlanType;
import com.benefitsync.api.repository.BenefitPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PlanService {
    private final BenefitPlanRepository planRepository;

    public PlanService(BenefitPlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    public PlanCatalogResponse getPlanCatalog() {
        return new PlanCatalogResponse(
                findByType(PlanType.HEALTH),
                findByType(PlanType.DENTAL),
                findByType(PlanType.VISION)
        );
    }

    public BenefitPlan getPlanById(String planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown plan id: " + planId));
    }

    private List<PlanDto> findByType(PlanType type) {
        return planRepository.findByTypeOrderByMonthlyCostAsc(type).stream()
                .map(PlanDto::from)
                .toList();
    }
}
