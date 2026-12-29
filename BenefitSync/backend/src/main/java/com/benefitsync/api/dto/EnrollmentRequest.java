package com.benefitsync.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Plan selections. {@code employeeId} is optional and only accepted when it
 * matches the logged-in employee; the server always uses the token's employee.
 */
public record EnrollmentRequest(
        String employeeId,
        @NotBlank String healthPlanId,
        @NotBlank String dentalPlanId,
        @NotBlank String visionPlanId
) {
}
