package com.shailesh.customerservice.exception;

public class PolicyServiceUnavailableException extends RuntimeException {

    public PolicyServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}