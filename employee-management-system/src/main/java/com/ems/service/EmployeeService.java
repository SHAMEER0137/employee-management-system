package com.ems.service;

import com.ems.exception.*;
import com.ems.model.*;
import com.ems.repository.EmployeeRepository;
import com.ems.util.Validator;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Business logic layer: validation, rules and reports (Collections + Streams). */
public class EmployeeService {
    private final EmployeeRepository repo;

    public EmployeeService(EmployeeRepository repo) { this.repo = repo; }

    public Employee add(String name, String email, Department dept, double salary, LocalDate joined) {
        Validator.name(name); Validator.email(email); Validator.salary(salary);
        if (repo.findByEmail(email).isPresent())
            throw new DuplicateEmployeeException("Email already registered: " + email);
        return repo.save(new Employee(repo.nextId(), name.trim(), email.trim(), dept, salary, joined));
    }

    public Employee getById(int id) {
        return repo.findById(id).orElseThrow(() -> new EmployeeNotFoundException("No employee with id " + id));
    }

    public Employee update(int id, String name, String email, Department dept, double salary) {
        Employee e = getById(id);
        Validator.name(name); Validator.email(email); Validator.salary(salary);
        repo.findByEmail(email).filter(o -> o.getId() != id).ifPresent(o -> {
            throw new DuplicateEmployeeException("Email already registered: " + email);
        });
        e.setName(name.trim()); e.setEmail(email.trim()); e.setDepartment(dept); e.setSalary(salary);
        return repo.save(e);
    }

    public void delete(int id) {
        if (!repo.deleteById(id)) throw new EmployeeNotFoundException("No employee with id " + id);
    }

    public List<Employee> listAll() {
        return repo.findAll().stream().sorted().collect(Collectors.toList());
    }

    public List<Employee> searchByName(String keyword) {
        String k = keyword.toLowerCase();
        return repo.findAll().stream().filter(e -> e.getName().toLowerCase().contains(k)).sorted()
                .collect(Collectors.toList());
    }

    public List<Employee> sortBySalaryDesc() {
        return repo.findAll().stream()
                .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
                .collect(Collectors.toList());
    }

    public Optional<Employee> highestPaid() {
        return repo.findAll().stream().max(Comparator.comparingDouble(Employee::getSalary));
    }

    public Map<Department, List<Employee>> groupByDepartment() {
        return repo.findAll().stream().sorted()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new, Collectors.toList()));
    }

    public Map<Department, Double> averageSalaryByDepartment() {
        return repo.findAll().stream().collect(Collectors.groupingBy(
                Employee::getDepartment, TreeMap::new, Collectors.averagingDouble(Employee::getSalary)));
    }

    /** Give every employee in a department a percentage raise; returns how many were updated. */
    public int applyRaise(Department dept, double percent) {
        if (percent <= 0) throw new InvalidEmployeeException("Raise percent must be > 0.");
        List<Employee> targets = repo.findAll().stream()
                .filter(e -> e.getDepartment() == dept).collect(Collectors.toList());
        targets.forEach(e -> { e.setSalary(e.getSalary() * (1 + percent / 100)); repo.save(e); });
        return targets.size();
    }
}
