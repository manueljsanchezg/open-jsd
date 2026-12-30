package com.openjsd.api_service.jobs.mapper;

import org.springframework.stereotype.Component;

import com.openjsd.api_service.jobs.controller.dto.JobResponse;
import com.openjsd.api_service.jobs.model.Job;

@Component
public class JobMapper {

    public JobResponse toResponse(Job job) {
        return new JobResponse(
                job.getId(),
                job.getType(),
                job.getPayload(),
                job.getStatus(),
                job.getPriority(),
                job.getCreatedAt(),
                job.getScheduledAt(),
                job.getStartedAt(),
                job.getCompletedAt(),
                job.getAttempts(),
                job.getMaxAttempts(),
                job.getErrorMessage());
    }
}
