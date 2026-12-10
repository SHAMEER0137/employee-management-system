package com.ems.model;

import java.time.LocalDate;
import java.util.Objects;

/** Domain entity. Fields are private (encapsulation) and exposed through getters/setters. */
public class Employee implements Comparable<Employee> {
    private final int id;
    private String name;
    private String email;
    private Department department;
    private double salary;
    private final LocalDate joiningDate;

    public Employee(int id, String name, String email, Department department,
                    double salary, LocalDate joiningDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.salary = salary;
        this.joiningDate = joiningDate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Department getDepartment() { return department; }
    public double getSalary() { return salary; }
    public LocalDate getJoiningDate() { return joiningDate; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setDepartment(Department department) { this.department = department; }
    public void setSalary(double salary) { this.salary = salary; }

    /** Serialise to one CSV line (used by the file repository). */
    public String toCsv() {
        return String.join(",", String.valueOf(id), name, email, department.name(),
                String.valueOf(salary), joiningDate.toString());
    }

    /** Rebuild an Employee from a CSV line. */
    public static Employee fromCsv(String line) {
        String[] p = line.split(",");
        if (p.length != 6) throw new IllegalArgumentException("Corrupt CSV line: " + line);
        return new Employee(Integer.parseInt(p[0]), p[1], p[2], Department.parse(p[3]),
                Double.parseDouble(p[4]), LocalDate.parse(p[5]));
    }

    @Override public int compareTo(Employee o) { return Integer.compare(id, o.id); }

    @Override public boolean equals(Object o) {
        return this == o || (o instanceof Employee e && id == e.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }

    @Override public String toString() {
        return String.format("%-4d %-20s %-28s %-12s %,12.2f  %s",
                id, name, email, department, salary, joiningDate);
    }
}
