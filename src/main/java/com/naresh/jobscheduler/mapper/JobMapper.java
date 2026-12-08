package com.naresh.jobscheduler.mapper;

import com.naresh.jobscheduler.domain.Job;
import com.naresh.jobscheduler.domain.JobExecution;
import com.naresh.jobscheduler.dto.response.JobExecutionResponse;
import com.naresh.jobscheduler.dto.response.JobResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface JobMapper {

    JobResponse toResponse(Job job);

    JobExecutionResponse toResponse(JobExecution execution);
}
