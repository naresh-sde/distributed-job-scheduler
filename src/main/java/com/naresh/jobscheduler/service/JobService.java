package com.naresh.jobscheduler.service;

import com.naresh.jobscheduler.dto.request.CreateJobRequest;
import com.naresh.jobscheduler.dto.response.JobExecutionResponse;
import com.naresh.jobscheduler.dto.response.JobResponse;

import java.util.List;

public interface JobService {

    JobResponse create(CreateJobRequest request);

    List<JobResponse> findAll();

    JobResponse findById(Long id);

    JobResponse triggerNow(Long id);

    JobResponse pause(Long id);

    JobResponse resume(Long id);

    List<JobExecutionResponse> executions(Long id);
}
