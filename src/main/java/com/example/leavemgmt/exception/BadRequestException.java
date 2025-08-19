package com.example.leavemgmt.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
