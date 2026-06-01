package com.benefitsync.api.service;

import com.benefitsync.api.dto.AdminStatsResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AdminStatsServiceTest {
    @Test
    void getStatsReturnsPortfolioDashboardMetrics() {
        BenefitDataStore dataStore = new BenefitDataStore();
        PlanService planService = new PlanService(dataStore);
        AdminStatsService adminStatsService = new AdminStatsService(dataStore, planService);

        AdminStatsResponse stats = adminStatsService.getStats();

        assertThat(stats.totalEmployees()).isEqualTo(5);
        assertThat(stats.totalEnrollments()).isEqualTo(4);
        assertThat(stats.mostPopularHealthPlan()).isEqualTo("Premium Health");
        assertThat(stats.healthPlanStats()).isNotEmpty();
        assertThat(stats.monthlyCostByDepartment()).extracting(AdminStatsResponse.CostStat::department)
                .contains("Engineering", "Finance", "Operations", "People");
    }
}
