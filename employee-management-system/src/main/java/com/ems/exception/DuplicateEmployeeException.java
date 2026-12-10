package com.ems.exception;

/** Thrown when an email is already registered. (custom unchecked exception). */
public class DuplicateEmployeeException extends RuntimeException {
    public DuplicateEmployeeException(String message) { super(message); }
}
