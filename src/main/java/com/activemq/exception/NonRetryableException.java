package com.activemq.exception;

public class NonRetryableException extends RuntimeException {
    public NonRetryableException(String m) { super(m); }
    public NonRetryableException(String message, Throwable cause) {
        super(message, cause);
    }
}