package com.benefitsync.api.repository;

import com.benefitsync.api.model.Enrollment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    @EntityGraph(attributePaths = {"employee", "healthPlan", "dentalPlan", "visionPlan"})
    Optional<Enrollment> findByEmployeeId(String employeeId);

    /** All enrollments with employee and plans loaded in one query, for admin stats. */
    @EntityGraph(attributePaths = {"employee", "healthPlan", "dentalPlan", "visionPlan"})
    List<Enrollment> findAllBy();
}
