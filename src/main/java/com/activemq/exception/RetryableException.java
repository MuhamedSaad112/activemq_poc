package com.activemq.exception;

public class RetryableException extends RuntimeException {
    public RetryableException(String m, Throwable c) { super(m, c); }
    public RetryableException(String message) {
        super(message);
    }
}