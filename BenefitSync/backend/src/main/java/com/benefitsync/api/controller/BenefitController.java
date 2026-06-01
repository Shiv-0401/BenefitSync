package com.benefitsync.api.controller;

import com.benefitsync.api.dto.AdminStatsResponse;
import com.benefitsync.api.dto.EnrollmentRequest;
import com.benefitsync.api.dto.EnrollmentResponse;
import com.benefitsync.api.dto.PlanCatalogResponse;
import com.benefitsync.api.service.AdminStatsService;
import com.benefitsync.api.service.EnrollmentService;
import com.benefitsync.api.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class BenefitController {
    private final PlanService planService;
    private final EnrollmentService enrollmentService;
    private final AdminStatsService adminStatsService;

    public BenefitController(PlanService planService, EnrollmentService enrollmentService, AdminStatsService adminStatsService) {
        this.planService = planService;
        this.enrollmentService = enrollmentService;
        this.adminStatsService = adminStatsService;
    }

    @GetMapping("/plans")
    public PlanCatalogResponse getPlans() {
        return planService.getPlanCatalog();
    }

    @PostMapping("/enrollment")
    public ResponseEntity<EnrollmentResponse> submitEnrollment(@Valid @RequestBody EnrollmentRequest request) {
        return ResponseEntity.ok(enrollmentService.submitEnrollment(request));
    }

    @GetMapping("/enrollment/current")
    public EnrollmentResponse getCurrentEnrollment() {
        return enrollmentService.getCurrentEnrollment();
    }

    @GetMapping("/admin/stats")
    public AdminStatsResponse getAdminStats() {
        return adminStatsService.getStats();
    }
}
