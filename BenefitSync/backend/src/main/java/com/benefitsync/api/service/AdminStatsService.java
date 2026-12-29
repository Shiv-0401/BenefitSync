package com.benefitsync.api.service;

import com.benefitsync.api.dto.AdminStatsResponse;
import com.benefitsync.api.model.BenefitPlan;
import com.benefitsync.api.model.Enrollment;
import com.benefitsync.api.repository.EmployeeRepository;
import com.benefitsync.api.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AdminStatsService {
    private final EnrollmentRepository enrollmentRepository;
    private final EmployeeRepository employeeRepository;

    public AdminStatsService(EnrollmentRepository enrollmentRepository, EmployeeRepository employeeRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public AdminStatsResponse getStats() {
        List<Enrollment> enrollments = enrollmentRepository.findAllBy();

        return new AdminStatsResponse(
                Math.toIntExact(employeeRepository.count()),
                enrollments.size(),
                mostPopular(enrollments, Enrollment::getHealthPlan),
                mostPopular(enrollments, Enrollment::getDentalPlan),
                mostPopular(enrollments, Enrollment::getVisionPlan),
                planStats(enrollments, Enrollment::getHealthPlan),
                planStats(enrollments, Enrollment::getDentalPlan),
                planStats(enrollments, Enrollment::getVisionPlan),
                costByDepartment(enrollments)
        );
    }

    private String mostPopular(List<Enrollment> enrollments, Function<Enrollment, BenefitPlan> planSelector) {
        return planStats(enrollments, planSelector).stream()
                .max(Comparator.comparingLong(AdminStatsResponse.PlanStat::enrollments))
                .map(AdminStatsResponse.PlanStat::planName)
                .orElse("No enrollments");
    }

    private List<AdminStatsResponse.PlanStat> planStats(List<Enrollment> enrollments, Function<Enrollment, BenefitPlan> planSelector) {
        Map<String, Long> countsByPlanName = enrollments.stream()
                .collect(Collectors.groupingBy(enrollment -> planSelector.apply(enrollment).getName(), Collectors.counting()));

        return countsByPlanName.entrySet().stream()
                .map(entry -> new AdminStatsResponse.PlanStat(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(AdminStatsResponse.PlanStat::planName))
                .toList();
    }

    private List<AdminStatsResponse.CostStat> costByDepartment(List<Enrollment> enrollments) {
        return enrollments.stream()
                .collect(Collectors.groupingBy(
                        enrollment -> enrollment.getEmployee().getDepartment(),
                        Collectors.averagingDouble(enrollment -> enrollment.getMonthlyCost().doubleValue())
                ))
                .entrySet()
                .stream()
                .map(entry -> new AdminStatsResponse.CostStat(
                        entry.getKey(),
                        BigDecimal.valueOf(entry.getValue()).setScale(2, RoundingMode.HALF_UP).doubleValue()
                ))
                .sorted(Comparator.comparing(AdminStatsResponse.CostStat::department))
                .toList();
    }
}
