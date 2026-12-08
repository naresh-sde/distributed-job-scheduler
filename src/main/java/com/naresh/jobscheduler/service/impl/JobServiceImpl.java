package com.naresh.jobscheduler.service.impl;

import com.naresh.jobscheduler.domain.Job;
import com.naresh.jobscheduler.domain.JobStatus;
import com.naresh.jobscheduler.dto.request.CreateJobRequest;
import com.naresh.jobscheduler.dto.response.JobExecutionResponse;
import com.naresh.jobscheduler.dto.response.JobResponse;
import com.naresh.jobscheduler.exception.JobNotFoundException;
import com.naresh.jobscheduler.mapper.JobMapper;
import com.naresh.jobscheduler.repository.JobExecutionRepository;
import com.naresh.jobscheduler.repository.JobRepository;
import com.naresh.jobscheduler.service.JobService;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final JobExecutionRepository executionRepository;
    private final JobMapper mapper;

    public JobServiceImpl(JobRepository jobRepository,
                         JobExecutionRepository executionRepository,
                         JobMapper mapper) {
        this.jobRepository = jobRepository;
        this.executionRepository = executionRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public JobResponse create(CreateJobRequest request) {
        CronExpression cron = parseCron(request.cronExpression());
        Instant now = Instant.now();

        Job job = new Job();
        job.setName(request.name());
        job.setCronExpression(request.cronExpression());
        job.setJobType(request.jobType());
        job.setPayload(request.payload());
        job.setStatus(JobStatus.ACTIVE);
        job.setNextRunAt(cron.next(now));
        job.setCreatedAt(now);
        job.setUpdatedAt(now);

        return mapper.toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> findAll() {
        return jobRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponse findById(Long id) {
        return mapper.toResponse(getJob(id));
    }

    @Override
    @Transactional
    public JobResponse triggerNow(Long id) {
        Job job = getJob(id);
        job.setStatus(JobStatus.ACTIVE);
        job.setNextRunAt(Instant.now());
        job.setUpdatedAt(Instant.now());
        return mapper.toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional
    public JobResponse pause(Long id) {
        Job job = getJob(id);
        job.setStatus(JobStatus.PAUSED);
        job.setUpdatedAt(Instant.now());
        return mapper.toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional
    public JobResponse resume(Long id) {
        Job job = getJob(id);
        Instant now = Instant.now();
        job.setStatus(JobStatus.ACTIVE);
        if (job.getNextRunAt() == null || job.getNextRunAt().isBefore(now)) {
            job.setNextRunAt(parseCron(job.getCronExpression()).next(now));
        }
        job.setUpdatedAt(now);
        return mapper.toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobExecutionResponse> executions(Long id) {
        getJob(id);
        return executionRepository.findByJobIdOrderByStartedAtDesc(id).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private Job getJob(Long id) {
        return jobRepository.findById(id).orElseThrow(() -> new JobNotFoundException(id));
    }

    private CronExpression parseCron(String expression) {
        if (!CronExpression.isValidExpression(expression)) {
            throw new IllegalArgumentException("Invalid cron expression: " + expression);
        }
        return CronExpression.parse(expression);
    }
}
