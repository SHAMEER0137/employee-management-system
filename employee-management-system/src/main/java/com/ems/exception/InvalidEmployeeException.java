package com.ems.exception;

/** Thrown when input data fails validation. (custom unchecked exception). */
public class InvalidEmployeeException extends RuntimeException {
    public InvalidEmployeeException(String message) { super(message); }
}
