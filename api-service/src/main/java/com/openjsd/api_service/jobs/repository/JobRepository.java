package com.openjsd.api_service.jobs.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.openjsd.api_service.jobs.model.Job;

public interface JobRepository extends JpaRepository<Job, UUID> {

    Optional<Job> findByOwnerSubjectAndIdempotencyKey(String ownerSubject, String idempotencyKey);
}
