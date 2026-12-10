package com.ems.repository;

import com.ems.model.Employee;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.*;

/** Persists employees to a CSV file so data survives restarts (inheritance + file I/O). */
public class FileEmployeeRepository extends InMemoryEmployeeRepository {
    private final Path file;

    public FileEmployeeRepository(Path file) {
        this.file = file;
        load();
    }

    private void load() {
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file)) {
                if (!line.isBlank()) { Employee e = Employee.fromCsv(line); store.put(e.getId(), e); }
            }
        } catch (IOException ex) { throw new UncheckedIOException("Cannot read " + file, ex); }
    }

    private void flush() {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            List<String> lines = new ArrayList<>();
            store.values().forEach(e -> lines.add(e.toCsv()));
            Files.write(file, lines);
        } catch (IOException ex) { throw new UncheckedIOException("Cannot write " + file, ex); }
    }

    @Override public Employee save(Employee e) { Employee r = super.save(e); flush(); return r; }
    @Override public boolean deleteById(int id) { boolean r = super.deleteById(id); if (r) flush(); return r; }
}
