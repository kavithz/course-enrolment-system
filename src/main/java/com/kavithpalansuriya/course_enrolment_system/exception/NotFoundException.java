package com.kavithpalansuriya.course_enrolment_system.exception;

// This error is used when a record cannot be found
public class NotFoundException extends RuntimeException {

    // Keep the reason so the API can include it in the error response
    public NotFoundException(String message) {
        super(message);
    }
}
