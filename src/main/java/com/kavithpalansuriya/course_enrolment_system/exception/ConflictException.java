package com.kavithpalansuriya.course_enrolment_system.exception;

// This error is used when a request conflicts with existing data
public class ConflictException extends RuntimeException {

    // Keep the reason so the API can include it in the error response
    public ConflictException(String message) {
        super(message);
    }
}
