package com.benefitsync.api.repository;

import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.PlanType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BenefitPlanRepository extends JpaRepository<BenefitPlan, String> {
    List<BenefitPlan> findByTypeOrderByMonthlyCostAsc(PlanType type);
}
