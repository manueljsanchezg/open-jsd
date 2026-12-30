
package com.openjsd.api_service.jobs.controller.dto;

import java.time.Instant;
import java.util.UUID;

import com.openjsd.api_service.jobs.model.Priority;
import com.openjsd.api_service.jobs.model.Status;
import com.openjsd.api_service.jobs.model.Type;

public record JobResponse(
        UUID id,
        Type type,
        String payload,
        Status status,
        Priority priority,
        Instant createdAt,
        Instant scheduledAt,
        Instant startedAt,
        Instant completedAt,
        Integer attempts,
        Integer maxAttempts,
        String errorMessage) {
}
