package com.benefitsync.api.dto;

import java.util.List;

public record AdminStatsResponse(
        int totalEmployees,
        int totalEnrollments,
        String mostPopularHealthPlan,
        String mostPopularDentalPlan,
        String mostPopularVisionPlan,
        List<PlanStat> healthPlanStats,
        List<PlanStat> dentalPlanStats,
        List<PlanStat> visionPlanStats,
        List<CostStat> monthlyCostByDepartment
) {
    public record PlanStat(String planName, long enrollments) {
    }

    public record CostStat(String department, double averageMonthlyCost) {
    }
}
