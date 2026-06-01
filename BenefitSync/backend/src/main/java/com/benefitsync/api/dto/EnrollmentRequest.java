package com.benefitsync.api.dto;

import jakarta.validation.constraints.NotBlank;

public record EnrollmentRequest(
        @NotBlank String employeeId,
        @NotBlank String healthPlanId,
        @NotBlank String dentalPlanId,
        @NotBlank String visionPlanId
) {
}
