package com.ems;

import com.ems.exception.*;
import com.ems.model.*;
import com.ems.repository.*;
import com.ems.service.EmployeeService;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

/** Console UI (presentation layer). Talks only to EmployeeService. */
public class Main {
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        EmployeeService service = new EmployeeService(
                new FileEmployeeRepository(Paths.get("data", "employees.csv")));
        System.out.println("=== Employee Management System ===");
        boolean running = true;
        while (running) {
            menu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> add(service);
                    case "2" -> print(service.listAll());
                    case "3" -> System.out.println(service.getById(readInt("Id: ")));
                    case "4" -> update(service);
                    case "5" -> { service.delete(readInt("Id: ")); System.out.println("Deleted."); }
                    case "6" -> { System.out.print("Keyword: "); print(service.searchByName(in.nextLine())); }
                    case "7" -> print(service.sortBySalaryDesc());
                    case "8" -> service.groupByDepartment().forEach((d, l) -> { System.out.println("\n[" + d + "]"); print(l); });
                    case "9" -> service.averageSalaryByDepartment()
                            .forEach((d, a) -> System.out.printf("%-12s avg salary: %,.2f%n", d, a));
                    case "10" -> System.out.println(service.highestPaid().map(Employee::toString).orElse("No employees."));
                    case "11" -> {
                        Department d = Department.parse(ask("Department: "));
                        int n = service.applyRaise(d, readDouble("Raise %: "));
                        System.out.println(n + " employee(s) updated.");
                    }
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (EmployeeNotFoundException | DuplicateEmployeeException
                     | InvalidEmployeeException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private static void menu() {
        System.out.println("""

                1 Add            2 List all       3 Find by id     4 Update
                5 Delete         6 Search name    7 Sort by salary 8 Group by dept
                9 Avg salary/dept  10 Highest paid  11 Dept raise   0 Exit""");
        System.out.print("Choose: ");
    }

    private static void add(EmployeeService s) {
        Employee e = s.add(ask("Name: "), ask("Email: "), Department.parse(ask("Department " + Arrays.toString(Department.values()) + ": ")),
                readDouble("Salary: "), LocalDate.now());
        System.out.println("Added: " + e);
    }

    private static void update(EmployeeService s) {
        int id = readInt("Id: ");
        Employee e = s.update(id, ask("New name: "), ask("New email: "),
                Department.parse(ask("New department: ")), readDouble("New salary: "));
        System.out.println("Updated: " + e);
    }

    private static void print(List<Employee> list) {
        if (list.isEmpty()) { System.out.println("(none)"); return; }
        list.forEach(System.out::println);
    }

    private static String ask(String p) { System.out.print(p); return in.nextLine(); }
    private static int readInt(String p) {
        try { return Integer.parseInt(ask(p).trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Please enter a whole number."); }
    }
    private static double readDouble(String p) {
        try { return Double.parseDouble(ask(p).trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Please enter a number."); }
    }
}
