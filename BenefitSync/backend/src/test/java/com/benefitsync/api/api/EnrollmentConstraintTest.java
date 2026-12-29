package com.benefitsync.api.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EnrollmentConstraintTest {
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void databaseAllowsOnlyOneCurrentEnrollmentPerEmployee() {
        // Bypasses the application on purpose: the database constraint itself must hold.
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO enrollments (employee_id, health_plan_id, dental_plan_id, vision_plan_id, monthly_cost, effective_date)
                VALUES ('emp-1001', 'health-basic', 'dental-standard', 'vision-basic', 157.00, DATE '2027-01-01')
                """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
