package com.openjsd.api_service.jobs.model;

/**
 * Status
 */
public enum Status {
    PENDING, QUEUED, RUNNING, SUCCEEDED, FAILED, RETRY_WAIT, CANCELLED, DEAD_LETTERED
}
