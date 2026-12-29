package com.benefitsync.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "benefit_plans")
public class BenefitPlan {
    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_type", nullable = false)
    private PlanType type;

    @Column(name = "monthly_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyCost;

    @Column(name = "coverage_level", nullable = false)
    private String coverageLevel;

    @Column(nullable = false)
    private String description;

    protected BenefitPlan() {
        // for JPA
    }

    public BenefitPlan(String id, String name, PlanType type, BigDecimal monthlyCost, String coverageLevel, String description) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.monthlyCost = monthlyCost;
        this.coverageLevel = coverageLevel;
        this.description = description;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public PlanType getType() { return type; }
    public BigDecimal getMonthlyCost() { return monthlyCost; }
    public String getCoverageLevel() { return coverageLevel; }
    public String getDescription() { return description; }
}
