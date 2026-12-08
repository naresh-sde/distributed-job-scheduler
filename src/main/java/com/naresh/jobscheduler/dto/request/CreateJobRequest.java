package com.naresh.jobscheduler.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateJobRequest(
        @NotBlank String name,
        @NotBlank String cronExpression,
        @NotBlank String jobType,
        String payload
) {
}
