package com.naresh.jobscheduler.service.impl;

import com.naresh.jobscheduler.domain.ExecutionStatus;
import com.naresh.jobscheduler.domain.Job;
import com.naresh.jobscheduler.domain.JobExecution;
import com.naresh.jobscheduler.domain.JobStatus;
import com.naresh.jobscheduler.lock.DistributedLock;
import com.naresh.jobscheduler.repository.JobExecutionRepository;
import com.naresh.jobscheduler.repository.JobRepository;
import com.naresh.jobscheduler.service.JobSchedulerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class JobSchedulerServiceImpl implements JobSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(JobSchedulerServiceImpl.class);
    private static final String LEADER_LOCK_KEY = "scheduler:leader";

    private final JobRepository jobRepository;
    private final JobExecutionRepository executionRepository;
    private final DistributedLock lock;
    private final long lockTtlSeconds;
    private final int maxAttempts;
    private final long retryBackoffMs;

    public JobSchedulerServiceImpl(JobRepository jobRepository,
                                   JobExecutionRepository executionRepository,
                                   DistributedLock lock,
                                   @Value("${scheduler.lock-ttl-seconds:10}") long lockTtlSeconds,
                                   @Value("${scheduler.max-attempts:3}") int maxAttempts,
                                   @Value("${scheduler.retry-backoff-ms:1000}") long retryBackoffMs) {
        this.jobRepository = jobRepository;
        this.executionRepository = executionRepository;
        this.lock = lock;
        this.lockTtlSeconds = lockTtlSeconds;
        this.maxAttempts = maxAttempts;
        this.retryBackoffMs = retryBackoffMs;
    }

    @Override
    @Scheduled(fixedDelayString = "${scheduler.poll-interval-ms:5000}")
    public void runDueJobs() {
        if (!lock.tryLock(LEADER_LOCK_KEY, Duration.ofSeconds(lockTtlSeconds))) {
            return;
        }
        try {
            Instant now = Instant.now();
            List<Job> dueJobs = jobRepository.findByStatusAndNextRunAtLessThanEqual(JobStatus.ACTIVE, now);
            dueJobs.forEach(this::execute);
        } finally {
            lock.unlock(LEADER_LOCK_KEY);
        }
    }

    private void execute(Job job) {
        Instant startedAt = Instant.now();
        int attempt = 0;
        ExecutionStatus status = ExecutionStatus.FAILED;
        String error = null;

        while (attempt < maxAttempts) {
            attempt++;
            try {
                perform(job);
                status = ExecutionStatus.SUCCESS;
                error = null;
                break;
            } catch (Exception ex) {
                status = ExecutionStatus.FAILED;
                error = ex.getMessage();
                log.warn("Job {} attempt {}/{} failed: {}", job.getId(), attempt, maxAttempts, error);
                backoff();
            }
        }

        recordExecution(job, status, attempt, startedAt, error);
        reschedule(job);
    }

    private void perform(Job job) {
        switch (job.getJobType()) {
            case "NOOP" -> {
            }
            case "SAMPLE" -> sleep(500);
            case "FAIL" -> throw new IllegalStateException("Simulated failure for job " + job.getId());
            default -> throw new IllegalArgumentException("Unknown job type: " + job.getJobType());
        }
    }

    private void recordExecution(Job job, ExecutionStatus status, int attempt, Instant startedAt, String error) {
        JobExecution execution = new JobExecution();
        execution.setJobId(job.getId());
        execution.setStatus(status);
        execution.setAttempt(attempt);
        execution.setStartedAt(startedAt);
        execution.setFinishedAt(Instant.now());
        execution.setErrorMessage(error);
        executionRepository.save(execution);
    }

    private void reschedule(Job job) {
        Instant now = Instant.now();
        job.setLastRunAt(now);
        job.setUpdatedAt(now);

        Instant next = CronExpression.parse(job.getCronExpression()).next(now);
        job.setNextRunAt(next);
        if (next == null) {
            job.setStatus(JobStatus.COMPLETED);
        }
        jobRepository.save(job);
    }

    private void backoff() {
        try {
            Thread.sleep(retryBackoffMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
