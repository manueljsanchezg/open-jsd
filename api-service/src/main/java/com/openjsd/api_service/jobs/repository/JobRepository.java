package com.openjsd.api_service.jobs.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.openjsd.api_service.jobs.model.Job;
import com.openjsd.api_service.jobs.model.Status;
import com.openjsd.api_service.jobs.model.Type;

public interface JobRepository extends JpaRepository<Job, UUID> {

    @Query("select j from Job j where j.ownerSubject = :ownerSubject "
            + "and (:status is null or j.status = :status) "
            + "and (:type is null or j.type = :type)")
    Page<Job> findAllByOwnerSubjectAndFilters(
            @Param("ownerSubject") String ownerSubject,
            @Param("status") Status status,
            @Param("type") Type type,
            Pageable pageable);

    Optional<Job> findByIdAndOwnerSubject(UUID id, String ownerSubject);
    Optional<Job> findByOwnerSubjectAndIdempotencyKey(String ownerSubject, String idempotencyKey);
}
