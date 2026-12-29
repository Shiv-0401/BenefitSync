package com.benefitsync.api.controller;

import com.benefitsync.api.dto.AdminStatsResponse;
import com.benefitsync.api.dto.EnrollmentRequest;
import com.benefitsync.api.dto.EnrollmentResponse;
import com.benefitsync.api.dto.PlanCatalogResponse;
import com.benefitsync.api.security.TokenService;
import com.benefitsync.api.service.AdminStatsService;
import com.benefitsync.api.service.EnrollmentService;
import com.benefitsync.api.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Who may call what is set in SecurityConfig: any logged-in user for /plans,
 * EMPLOYEE for /enrollment, ADMIN for /admin.
 */
@RestController
@RequestMapping("/api")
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
    public EnrollmentResponse submitEnrollment(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody EnrollmentRequest request) {
        String employeeId = employeeIdOf(jwt);
        // The employee always comes from the token. A different employeeId in the body is refused.
        if (request.employeeId() != null && !request.employeeId().equals(employeeId)) {
            throw new AccessDeniedException("You can only change your own enrollment.");
        }
        return enrollmentService.submitEnrollment(employeeId, request);
    }

    @GetMapping("/enrollment/current")
    public EnrollmentResponse getCurrentEnrollment(@AuthenticationPrincipal Jwt jwt) {
        return enrollmentService.getCurrentEnrollment(employeeIdOf(jwt));
    }

    @GetMapping("/admin/stats")
    public AdminStatsResponse getAdminStats() {
        return adminStatsService.getStats();
    }

    private static String employeeIdOf(Jwt jwt) {
        String employeeId = jwt.getClaimAsString(TokenService.EMPLOYEE_ID_CLAIM);
        if (employeeId == null) {
            throw new AccessDeniedException("This login is not linked to an employee.");
        }
        return employeeId;
    }
}
