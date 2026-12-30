package com.openjsd.api_service.jobs.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openjsd.api_service.jobs.controller.dto.CreateJobRequest;
import com.openjsd.api_service.jobs.controller.dto.JobResponse;
import com.openjsd.api_service.jobs.mapper.JobMapper;
import com.openjsd.api_service.jobs.model.Job;
import com.openjsd.api_service.jobs.service.JobService;
import com.openjsd.api_service.jobs.service.command.CreateJobCommand;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {

    private JobService jobService;
    private final JobMapper jobMapper;

    public JobController(JobService jobService, JobMapper jobMapper) {
        this.jobService = jobService;
        this.jobMapper = jobMapper;
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(
        @Valid @RequestBody CreateJobRequest request,
        @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
        JwtAuthenticationToken authentication
    ) {
        String ownerSubject = authentication.getToken().getSubject();

        CreateJobCommand command = new CreateJobCommand(
            ownerSubject,
            request.type(),
            request.payload(),
            request.priority(),
            request.scheduledAt(),
            idempotencyKey
        );

        Job job = jobService.createJob(command);

        JobResponse response = jobMapper.toResponse(job);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
