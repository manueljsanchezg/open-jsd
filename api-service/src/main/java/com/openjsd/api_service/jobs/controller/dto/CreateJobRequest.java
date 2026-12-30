
package com.openjsd.api_service.jobs.controller.dto;

import java.time.Instant;

import com.openjsd.api_service.jobs.model.Priority;
import com.openjsd.api_service.jobs.model.Type;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.FutureOrPresent;

public record CreateJobRequest(
        @NotNull Type type,
        @NotBlank String payload,
        Priority priority,
        @FutureOrPresent Instant scheduledAt) {
}
