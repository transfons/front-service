package com.vibank.frontservice.api.exception;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}