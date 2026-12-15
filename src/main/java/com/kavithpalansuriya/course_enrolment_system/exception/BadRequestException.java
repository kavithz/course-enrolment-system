package com.kavithpalansuriya.course_enrolment_system.exception;

// This error is used when a request is invalid
public class BadRequestException extends RuntimeException {

    // Keep the reason so the API can include it in the error response
    public BadRequestException(String message) {
        super(message);
    }
}
