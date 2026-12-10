package com.ems.model;

/** Departments an employee can belong to (enum = fixed set of constants). */
public enum Department {
    ENGINEERING, HR, FINANCE, SALES, SUPPORT;

    /** Case-insensitive lookup that throws a clear error for bad input. */
    public static Department parse(String text) {
        try {
            return Department.valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException(
                "Unknown department '" + text + "'. Valid: " + java.util.Arrays.toString(values()));
        }
    }
}
