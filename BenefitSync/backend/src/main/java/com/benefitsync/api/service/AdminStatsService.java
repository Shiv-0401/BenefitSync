package com.benefitsync.api.service;

import com.benefitsync.api.dto.AdminStatsResponse;
import com.benefitsync.api.model.Employee;
import com.benefitsync.api.model.Enrollment;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AdminStatsService {
    private final BenefitDataStore dataStore;
    private final PlanService planService;

    public AdminStatsService(BenefitDataStore dataStore, PlanService planService) {
        this.dataStore = dataStore;
        this.planService = planService;
    }

    public AdminStatsResponse getStats() {
        List<Enrollment> enrollments = dataStore.getEnrollments();

        return new AdminStatsResponse(
                dataStore.getEmployees().size(),
                enrollments.size(),
                mostPopular(enrollments, Enrollment::healthPlanId),
                mostPopular(enrollments, Enrollment::dentalPlanId),
                mostPopular(enrollments, Enrollment::visionPlanId),
                planStats(enrollments, Enrollment::healthPlanId),
                planStats(enrollments, Enrollment::dentalPlanId),
                planStats(enrollments, Enrollment::visionPlanId),
                costByDepartment(enrollments)
        );
    }

    private String mostPopular(List<Enrollment> enrollments, Function<Enrollment, String> planIdSelector) {
        return planStats(enrollments, planIdSelector).stream()
                .max(Comparator.comparingLong(AdminStatsResponse.PlanStat::enrollments))
                .map(AdminStatsResponse.PlanStat::planName)
                .orElse("No enrollments");
    }

    private List<AdminStatsResponse.PlanStat> planStats(List<Enrollment> enrollments, Function<Enrollment, String> planIdSelector) {
        Map<String, Long> grouped = enrollments.stream()
                .collect(Collectors.groupingBy(planIdSelector, Collectors.counting()));

        return grouped.entrySet().stream()
                .map(entry -> new AdminStatsResponse.PlanStat(planService.getPlanById(entry.getKey()).name(), entry.getValue()))
                .sorted(Comparator.comparing(AdminStatsResponse.PlanStat::planName))
                .toList();
    }

    private List<AdminStatsResponse.CostStat> costByDepartment(List<Enrollment> enrollments) {
        Map<String, Employee> employeeById = dataStore.getEmployees().stream()
                .collect(Collectors.toMap(Employee::id, Function.identity()));

        return enrollments.stream()
                .collect(Collectors.groupingBy(
                        enrollment -> employeeById.get(enrollment.employeeId()).department(),
                        Collectors.averagingDouble(enrollment -> enrollment.monthlyCost().doubleValue())
                ))
                .entrySet()
                .stream()
                .map(entry -> new AdminStatsResponse.CostStat(
                        entry.getKey(),
                        java.math.BigDecimal.valueOf(entry.getValue()).setScale(2, RoundingMode.HALF_UP).doubleValue()
                ))
                .sorted(Comparator.comparing(AdminStatsResponse.CostStat::department))
                .toList();
    }
}
