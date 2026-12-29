package com.benefitsync.api.service;

import com.benefitsync.api.dto.AdminStatsResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs against the Flyway-migrated sample data in a private in-memory database. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AdminStatsServiceTest {
    @Autowired
    private AdminStatsService adminStatsService;

    @Test
    void getStatsReturnsPortfolioDashboardMetrics() {
        AdminStatsResponse stats = adminStatsService.getStats();

        assertThat(stats.totalEmployees()).isEqualTo(5);
        assertThat(stats.totalEnrollments()).isEqualTo(4);
        assertThat(stats.mostPopularHealthPlan()).isEqualTo("Premium Health");
        assertThat(stats.healthPlanStats()).isNotEmpty();
        assertThat(stats.monthlyCostByDepartment()).extracting(AdminStatsResponse.CostStat::department)
                .contains("Engineering", "Finance", "Operations", "People");
    }
}
