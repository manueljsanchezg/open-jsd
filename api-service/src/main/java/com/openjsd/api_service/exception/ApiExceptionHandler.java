package com.openjsd.api_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.openjsd.api_service.jobs.exception.JobNotFoundException;
import com.openjsd.api_service.jobs.exception.JobStateConflictException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(JobNotFoundException.class)
    public ResponseEntity<ApiError> handleJobNotFound(JobNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("JOB_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(JobStateConflictException.class)
    public ResponseEntity<ApiError> handleJobStateConflict(JobStateConflictException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("JOB_STATE_CONFLICT", exception.getMessage()));
    }

    @ExceptionHandler(InvalidPaginationException.class)
    public ResponseEntity<ApiError> handleInvalidPagination(InvalidPaginationException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_PAGINATION", exception.getMessage()));
    }
}
