package com.ecom.web.rest.errors;

import org.springframework.http.HttpStatus;

/**
 * Base exception for application-specific errors.
 * Carry an HTTP status and a message payload that will be serialized
 * to the client as an ApiResponseDTO via the global exception handler.
 */
public class BaseException extends RuntimeException {

    private final HttpStatus status;
    private final Object payload;

    public BaseException(HttpStatus status, String message) {
        this(status, message, null);
    }

    public BaseException(HttpStatus status, String message, Object payload) {
        super(message);
        this.status = status == null ? HttpStatus.INTERNAL_SERVER_ERROR : status;
        this.payload = payload;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public Object getPayload() {
        return payload;
    }
}
