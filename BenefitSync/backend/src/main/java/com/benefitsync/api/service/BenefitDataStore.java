package com.benefitsync.api.service;

import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.Employee;
import com.benefitsync.api.model.Enrollment;
import com.benefitsync.api.model.PlanType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class BenefitDataStore {
    private final List<BenefitPlan> plans = List.of(
            new BenefitPlan("health-basic", "Basic Health", PlanType.HEALTH, new BigDecimal("126.00"), "Employee only", "Affordable preventive care and essential medical coverage."),
            new BenefitPlan("health-premium", "Premium Health", PlanType.HEALTH, new BigDecimal("214.00"), "Employee + spouse", "Lower deductibles, expanded provider access, and specialist coverage."),
            new BenefitPlan("health-family", "Family Health", PlanType.HEALTH, new BigDecimal("338.00"), "Family", "Comprehensive family coverage with strong prescription benefits."),
            new BenefitPlan("dental-standard", "Standard Dental", PlanType.DENTAL, new BigDecimal("22.00"), "Routine care", "Cleanings, basic exams, and standard dental coverage."),
            new BenefitPlan("dental-premium", "Premium Dental", PlanType.DENTAL, new BigDecimal("41.00"), "Enhanced care", "Orthodontia support and higher annual maximums."),
            new BenefitPlan("vision-basic", "Basic Vision", PlanType.VISION, new BigDecimal("9.00"), "Annual exam", "Annual exams and discounted lenses."),
            new BenefitPlan("vision-premium", "Premium Vision", PlanType.VISION, new BigDecimal("18.00"), "Frames + lenses", "Frame allowance, contacts, and premium lens options.")
    );

    private final List<Employee> employees = List.of(
            new Employee("emp-1001", "Maya", "Patel", "Engineering"),
            new Employee("emp-1002", "Jordan", "Lee", "Operations"),
            new Employee("emp-1003", "Avery", "Johnson", "Finance"),
            new Employee("emp-1004", "Sofia", "Garcia", "People"),
            new Employee("emp-1005", "Noah", "Kim", "Sales")
    );

    private final CopyOnWriteArrayList<Enrollment> enrollments = new CopyOnWriteArrayList<>();

    public BenefitDataStore() {
        enrollments.addAll(List.of(
                new Enrollment("emp-1001", "health-premium", "dental-premium", "vision-premium", new BigDecimal("273.00"), LocalDate.now().plusMonths(1).withDayOfMonth(1)),
                new Enrollment("emp-1002", "health-basic", "dental-standard", "vision-basic", new BigDecimal("157.00"), LocalDate.now().plusMonths(1).withDayOfMonth(1)),
                new Enrollment("emp-1003", "health-family", "dental-premium", "vision-basic", new BigDecimal("388.00"), LocalDate.now().plusMonths(1).withDayOfMonth(1)),
                new Enrollment("emp-1004", "health-premium", "dental-standard", "vision-premium", new BigDecimal("254.00"), LocalDate.now().plusMonths(1).withDayOfMonth(1))
        ));
    }

    public List<BenefitPlan> getPlans() {
        return plans;
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public List<Enrollment> getEnrollments() {
        return new ArrayList<>(enrollments);
    }

    public void saveEnrollment(Enrollment enrollment) {
        enrollments.removeIf(existing -> existing.employeeId().equals(enrollment.employeeId()));
        enrollments.add(enrollment);
    }
}
