package com.naresh.jobscheduler.dto.response;

import java.time.Instant;

public record JobExecutionResponse(
        Long id,
        Long jobId,
        String status,
        int attempt,
        Instant startedAt,
        Instant finishedAt,
        String errorMessage
) {
}
