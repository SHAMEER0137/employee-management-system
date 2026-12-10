package com.ems;

import com.ems.exception.*;
import com.ems.model.*;
import com.ems.repository.*;
import com.ems.service.EmployeeService;
import java.nio.file.*;
import java.time.LocalDate;

/** Dependency-free test runner: `java` exits with code 1 if any test fails. */
public class EmployeeServiceTest {
    static int passed = 0, failed = 0;

    interface Body { void run() throws Exception; }
    static void test(String name, Body b) {
        try { b.run(); passed++; System.out.println("PASS  " + name); }
        catch (Throwable t) { failed++; System.out.println("FAIL  " + name + " -> " + t); }
    }
    static void check(boolean c, String msg) { if (!c) throw new AssertionError(msg); }
    static <T extends Throwable> void expect(Class<T> type, Body b) {
        try { b.run(); } catch (Throwable t) { if (type.isInstance(t)) return; throw new AssertionError("Wrong exception " + t); }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
    static EmployeeService svc() { return new EmployeeService(new InMemoryEmployeeRepository()); }
    static final LocalDate D = LocalDate.of(2025, 1, 1);

    public static void main(String[] a) {
        test("add assigns incremental ids", () -> {
            EmployeeService s = svc();
            check(s.add("Asha", "asha@x.com", Department.HR, 1000, D).getId() == 1, "id1");
            check(s.add("Ravi", "ravi@x.com", Department.HR, 1000, D).getId() == 2, "id2");
        });
        test("duplicate email rejected", () -> {
            EmployeeService s = svc(); s.add("A", "a@x.com", Department.HR, 1, D);
            expect(DuplicateEmployeeException.class, () -> s.add("B", "A@x.com", Department.HR, 1, D));
        });
        test("invalid email / salary / name rejected", () -> {
            EmployeeService s = svc();
            expect(InvalidEmployeeException.class, () -> s.add("A", "bad", Department.HR, 1, D));
            expect(InvalidEmployeeException.class, () -> s.add("A", "a@x.com", Department.HR, -5, D));
            expect(InvalidEmployeeException.class, () -> s.add(" ", "a@x.com", Department.HR, 5, D));
        });
        test("not found throws", () -> expect(EmployeeNotFoundException.class, () -> svc().getById(99)));
        test("update and delete", () -> {
            EmployeeService s = svc(); s.add("A", "a@x.com", Department.HR, 10, D);
            s.update(1, "A2", "a2@x.com", Department.SALES, 20);
            check(s.getById(1).getDepartment() == Department.SALES, "dept");
            s.delete(1); expect(EmployeeNotFoundException.class, () -> s.getById(1));
        });
        test("sort by salary desc and highest paid", () -> {
            EmployeeService s = svc();
            s.add("A", "a@x.com", Department.HR, 10, D); s.add("B", "b@x.com", Department.HR, 30, D);
            s.add("C", "c@x.com", Department.HR, 20, D);
            check(s.sortBySalaryDesc().get(0).getName().equals("B"), "order");
            check(s.highestPaid().get().getName().equals("B"), "highest");
        });
        test("average salary per department", () -> {
            EmployeeService s = svc();
            s.add("A", "a@x.com", Department.HR, 10, D); s.add("B", "b@x.com", Department.HR, 30, D);
            check(s.averageSalaryByDepartment().get(Department.HR) == 20.0, "avg");
        });
        test("search by name is case-insensitive", () -> {
            EmployeeService s = svc(); s.add("Priya Nair", "p@x.com", Department.FINANCE, 5, D);
            check(s.searchByName("PRIYA").size() == 1, "search");
        });
        test("department raise", () -> {
            EmployeeService s = svc(); s.add("A", "a@x.com", Department.SALES, 100, D);
            check(s.applyRaise(Department.SALES, 10) == 1, "count");
            check(Math.abs(s.getById(1).getSalary() - 110) < 1e-9, "salary");
        });
        test("file repository persists across restarts", () -> {
            Path f = Files.createTempFile("ems", ".csv"); Files.delete(f);
            new EmployeeService(new FileEmployeeRepository(f)).add("A", "a@x.com", Department.HR, 10, D);
            check(new EmployeeService(new FileEmployeeRepository(f)).listAll().size() == 1, "reload");
            Files.deleteIfExists(f);
        });
        System.out.printf("%n%d passed, %d failed%n", passed, failed);
        if (failed > 0) System.exit(1);
    }
}
