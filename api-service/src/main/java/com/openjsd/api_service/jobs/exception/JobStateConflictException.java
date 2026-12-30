package com.openjsd.api_service.jobs.exception;

public class JobStateConflictException extends RuntimeException {
    public JobStateConflictException(String status) {
        super("Job cannot be cancelled from status: " + status);
    }
}
