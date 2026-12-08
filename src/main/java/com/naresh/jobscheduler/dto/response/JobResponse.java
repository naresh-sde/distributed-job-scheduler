package com.naresh.jobscheduler.dto.response;

import java.time.Instant;

public record JobResponse(
        Long id,
        String name,
        String cronExpression,
        String jobType,
        String status,
        Instant nextRunAt,
        Instant lastRunAt,
        Instant createdAt
) {
}
