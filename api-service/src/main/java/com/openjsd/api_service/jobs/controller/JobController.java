package com.openjsd.api_service.jobs.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openjsd.api_service.exception.InvalidPaginationException;
import com.openjsd.api_service.jobs.controller.dto.CreateJobRequest;
import com.openjsd.api_service.jobs.controller.dto.JobResponse;
import com.openjsd.api_service.jobs.controller.dto.PageResponse;
import com.openjsd.api_service.jobs.mapper.JobMapper;
import com.openjsd.api_service.jobs.model.Job;
import com.openjsd.api_service.jobs.model.Status;
import com.openjsd.api_service.jobs.model.Type;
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

    @GetMapping
    public ResponseEntity<PageResponse<JobResponse>> findAllJobsByOwner(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Type type,
            JwtAuthenticationToken authentication) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidPaginationException("Page must be non-negative and size must be between 1 and 100");
        }

        Page<Job> jobs = jobService.findAllJobsByOwner(
                authentication.getToken().getSubject(),
                status,
                type,
                PageRequest.of(page, size, Sort.by(direction, "createdAt")));
        Page<JobResponse> responsePage = jobs.map(jobMapper::toResponse);
        PageResponse<JobResponse> response = new PageResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages(),
                responsePage.isFirst(),
                responsePage.isLast());

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> findJobByIdAndOwner(@PathVariable UUID id,
            JwtAuthenticationToken authentication) {
        Job job = jobService.findJobByIdAndOwner(id, authentication.getToken().getSubject());
        JobResponse response = jobMapper.toResponse(job);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody CreateJobRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            JwtAuthenticationToken authentication) {
        String ownerSubject = authentication.getToken().getSubject();

        CreateJobCommand command = new CreateJobCommand(
                ownerSubject,
                request.type(),
                request.payload(),
                request.priority(),
                request.scheduledAt(),
                idempotencyKey);

        Job job = jobService.createJob(command);

        JobResponse response = jobMapper.toResponse(job);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<JobResponse> cancelJob(@PathVariable UUID id, JwtAuthenticationToken authentication) {
        String ownerSubject = authentication.getToken().getSubject();

        Job job = jobService.cancelJob(id, ownerSubject);
        JobResponse response = jobMapper.toResponse(job);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

}
