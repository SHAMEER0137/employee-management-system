package com.ems.util;

import com.ems.exception.InvalidEmployeeException;
import java.util.regex.Pattern;

/** Central place for input validation rules. */
public final class Validator {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private Validator() {}

    public static void name(String name) {
        if (name == null || name.isBlank() || name.contains(","))
            throw new InvalidEmployeeException("Name must be non-empty and must not contain commas.");
    }
    public static void email(String email) {
        if (email == null || !EMAIL.matcher(email).matches())
            throw new InvalidEmployeeException("Invalid email: " + email);
    }
    public static void salary(double salary) {
        if (salary <= 0) throw new InvalidEmployeeException("Salary must be greater than 0.");
    }
}
