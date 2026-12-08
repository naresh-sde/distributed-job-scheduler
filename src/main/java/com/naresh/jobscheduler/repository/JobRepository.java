package com.naresh.jobscheduler.repository;

import com.naresh.jobscheduler.domain.Job;
import com.naresh.jobscheduler.domain.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByStatusAndNextRunAtLessThanEqual(JobStatus status, Instant now);
}
