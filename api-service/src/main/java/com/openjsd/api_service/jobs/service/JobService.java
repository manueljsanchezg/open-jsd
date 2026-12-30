package com.openjsd.api_service.jobs.service;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openjsd.api_service.jobs.exception.JobNotFoundException;
import com.openjsd.api_service.jobs.exception.JobStateConflictException;
import com.openjsd.api_service.jobs.model.Job;
import com.openjsd.api_service.jobs.model.Priority;
import com.openjsd.api_service.jobs.model.Status;
import com.openjsd.api_service.jobs.model.Type;
import com.openjsd.api_service.jobs.repository.JobRepository;
import com.openjsd.api_service.jobs.service.command.CreateJobCommand;

@Service
public class JobService {

    private JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Transactional(readOnly = true)
    public Page<Job> findAllJobsByOwner(
            String ownerSubject,
            Status status,
            Type type,
            Pageable pageable) {
        return jobRepository.findAllByOwnerSubjectAndFilters(ownerSubject, status, type, pageable);
    }

    @Transactional(readOnly = true)
    public Job findJobByIdAndOwner(UUID id, String ownerSubject) {
        return jobRepository.findByIdAndOwnerSubject(id, ownerSubject)
                .orElseThrow(JobNotFoundException::new);
    }

    @Transactional
    public Job createJob(CreateJobCommand jobCommand) {

        if (jobCommand.idempotencyKey() != null) {
            Optional<Job> existingJob = jobRepository.findByOwnerSubjectAndIdempotencyKey(
                    jobCommand.ownerSubject(), jobCommand.idempotencyKey());

            if (existingJob.isPresent()) {
                return existingJob.get();
            }
        }

        Job job = new Job();

        job.setOwnerSubject(jobCommand.ownerSubject());
        job.setType(jobCommand.type());
        job.setPayload(jobCommand.payload());
        job.setStatus(Status.PENDING);
        job.setPriority(jobCommand.priority() != null ? jobCommand.priority() : Priority.MEDIUM);
        job.setScheduledAt(jobCommand.scheduledAt());
        job.setAttempts(0);
        job.setMaxAttempts(3);
        job.setIdempotencyKey(jobCommand.idempotencyKey());

        return jobRepository.save(job);
    }

    public Job cancelJob(UUID id, String ownerSubject) {
        Job existingJob = findJobByIdAndOwner(id, ownerSubject);

        Set<Status> cancellableStatuses = Set.of(
                Status.PENDING,
                Status.QUEUED);

        if (!cancellableStatuses.contains(existingJob.getStatus())) {
            throw new JobStateConflictException(existingJob.getStatus().name());
        }

        existingJob.setStatus(Status.CANCELLED);

        return jobRepository.save(existingJob);
    }
}
