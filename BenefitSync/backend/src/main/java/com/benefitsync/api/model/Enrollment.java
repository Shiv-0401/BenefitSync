package com.benefitsync.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * An employee's current enrollment. The database allows one row per
 * employee (unique constraint on employee_id); re-enrolling updates it.
 */
@Entity
@Table(name = "enrollments")
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "health_plan_id", nullable = false)
    private BenefitPlan healthPlan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dental_plan_id", nullable = false)
    private BenefitPlan dentalPlan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vision_plan_id", nullable = false)
    private BenefitPlan visionPlan;

    @Column(name = "monthly_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyCost;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    protected Enrollment() {
        // for JPA
    }

    public Enrollment(Employee employee) {
        this.employee = employee;
    }

    /** Replace the plan selection; the total is stored as it was priced at enrollment time. */
    public void choosePlans(BenefitPlan healthPlan, BenefitPlan dentalPlan, BenefitPlan visionPlan,
                            BigDecimal monthlyCost, LocalDate effectiveDate) {
        this.healthPlan = healthPlan;
        this.dentalPlan = dentalPlan;
        this.visionPlan = visionPlan;
        this.monthlyCost = monthlyCost;
        this.effectiveDate = effectiveDate;
    }

    public Long getId() { return id; }
    public Employee getEmployee() { return employee; }
    public BenefitPlan getHealthPlan() { return healthPlan; }
    public BenefitPlan getDentalPlan() { return dentalPlan; }
    public BenefitPlan getVisionPlan() { return visionPlan; }
    public BigDecimal getMonthlyCost() { return monthlyCost; }
    public LocalDate getEffectiveDate() { return effectiveDate; }
}
