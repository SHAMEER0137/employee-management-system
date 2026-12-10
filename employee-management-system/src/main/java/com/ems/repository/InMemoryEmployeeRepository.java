package com.ems.repository;

import com.ems.model.Employee;
import java.util.*;

/** HashMap-backed storage. Fast, used directly in unit tests. */
public class InMemoryEmployeeRepository implements EmployeeRepository {
    protected final Map<Integer, Employee> store = new LinkedHashMap<>();

    @Override public Employee save(Employee e) { store.put(e.getId(), e); return e; }
    @Override public Optional<Employee> findById(int id) { return Optional.ofNullable(store.get(id)); }
    @Override public Optional<Employee> findByEmail(String email) {
        return store.values().stream().filter(e -> e.getEmail().equalsIgnoreCase(email)).findFirst();
    }
    @Override public List<Employee> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean deleteById(int id) { return store.remove(id) != null; }
    @Override public int nextId() {
        return store.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }
}
