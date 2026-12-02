package com.umustudios.common;

import org.springframework.http.HttpStatus;

/** An error the client should see: the status and a short message. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
