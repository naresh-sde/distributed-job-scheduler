package com.naresh.jobscheduler.mapper;

import com.naresh.jobscheduler.domain.ExecutionStatus;
import com.naresh.jobscheduler.domain.Job;
import com.naresh.jobscheduler.domain.JobExecution;
import com.naresh.jobscheduler.domain.JobStatus;
import com.naresh.jobscheduler.dto.response.JobExecutionResponse;
import com.naresh.jobscheduler.dto.response.JobResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class JobMapperTest {

    private final JobMapper mapper = Mappers.getMapper(JobMapper.class);

    @Test
    void mapsJobToResponse() {
        Job job = new Job();
        job.setId(1L);
        job.setName("daily-report");
        job.setCronExpression("0 */5 * * * *");
        job.setJobType("SAMPLE");
        job.setStatus(JobStatus.ACTIVE);
        job.setCreatedAt(Instant.parse("2026-01-01T10:00:00Z"));

        JobResponse response = mapper.toResponse(job);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("daily-report");
        assertThat(response.status()).isEqualTo("ACTIVE");
    }

    @Test
    void mapsExecutionToResponse() {
        JobExecution execution = new JobExecution();
        execution.setId(10L);
        execution.setJobId(1L);
        execution.setStatus(ExecutionStatus.SUCCESS);
        execution.setAttempt(1);
        execution.setStartedAt(Instant.parse("2026-01-01T10:00:00Z"));

        JobExecutionResponse response = mapper.toResponse(execution);

        assertThat(response.jobId()).isEqualTo(1L);
        assertThat(response.status()).isEqualTo("SUCCESS");
        assertThat(response.attempt()).isEqualTo(1);
    }
}
