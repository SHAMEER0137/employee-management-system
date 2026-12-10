package com.ems.repository;

import com.ems.model.Employee;
import java.util.List;
import java.util.Optional;

/** Abstraction over storage. The service depends on this interface, not on a concrete class. */
public interface EmployeeRepository {
    Employee save(Employee employee);
    Optional<Employee> findById(int id);
    Optional<Employee> findByEmail(String email);
    List<Employee> findAll();
    boolean deleteById(int id);
    int nextId();
}
