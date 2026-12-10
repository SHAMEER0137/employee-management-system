package com.ems.exception;

/** Thrown when an employee id does not exist. (custom unchecked exception). */
public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String message) { super(message); }
}
