package com.naresh.jobscheduler.repository;

import com.naresh.jobscheduler.domain.JobExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobExecutionRepository extends JpaRepository<JobExecution, Long> {

    List<JobExecution> findByJobIdOrderByStartedAtDesc(Long jobId);
}
