package com.wiremit.transfer.exception;

import org.springframework.http.HttpStatus;

/** Carries an HTTP status and message from the service layer to the API handler. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    /** Builds a handled API error with the requested HTTP status. */
    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    /** Returns the HTTP status that should be used in the response. */
    public HttpStatus getStatus() {
        return status;
    }
}
