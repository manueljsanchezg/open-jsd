package com.openjsd.api_service.jobs.service.command;

import java.time.Instant;

import com.openjsd.api_service.jobs.model.Priority;
import com.openjsd.api_service.jobs.model.Type;

public record CreateJobCommand(
        String ownerSubject,
        Type type,
        String payload,
        Priority priority,
        Instant scheduledAt,
        String idempotencyKey) {
}
