package com.openjsd.api_service.jobs.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openjsd.api_service.jobs.model.Job;
import com.openjsd.api_service.jobs.model.Priority;
import com.openjsd.api_service.jobs.model.Status;
import com.openjsd.api_service.jobs.repository.JobRepository;
import com.openjsd.api_service.jobs.service.command.CreateJobCommand;

@Service
public class JobService {

    private JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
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
        job.setAttempts(0);
        job.setMaxAttempts(3);
        job.setIdempotencyKey(jobCommand.idempotencyKey());

        return jobRepository.save(job);
    }
}
