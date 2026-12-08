package com.naresh.jobscheduler.controller;

import com.naresh.jobscheduler.constant.ApiPaths;
import com.naresh.jobscheduler.dto.request.CreateJobRequest;
import com.naresh.jobscheduler.dto.response.JobExecutionResponse;
import com.naresh.jobscheduler.dto.response.JobResponse;
import com.naresh.jobscheduler.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.JOBS)
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public ResponseEntity<JobResponse> create(@Valid @RequestBody CreateJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(request));
    }

    @GetMapping
    public List<JobResponse> findAll() {
        return jobService.findAll();
    }

    @GetMapping("/{id}")
    public JobResponse findById(@PathVariable Long id) {
        return jobService.findById(id);
    }

    @PostMapping("/{id}/trigger")
    public JobResponse trigger(@PathVariable Long id) {
        return jobService.triggerNow(id);
    }

    @PatchMapping("/{id}/pause")
    public JobResponse pause(@PathVariable Long id) {
        return jobService.pause(id);
    }

    @PatchMapping("/{id}/resume")
    public JobResponse resume(@PathVariable Long id) {
        return jobService.resume(id);
    }

    @GetMapping("/{id}/executions")
    public List<JobExecutionResponse> executions(@PathVariable Long id) {
        return jobService.executions(id);
    }
}
