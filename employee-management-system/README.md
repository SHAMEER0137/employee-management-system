# Employee Management System (Java)

A layered, console-based Java application to manage employee records with CSV persistence.
Built to demonstrate core Java, OOP, Collections, Streams, exception handling, file I/O and testing.

## Features
- Add / view / update / delete employees (CRUD)
- Search by name, sort by salary, group by department
- Average salary per department, highest-paid employee, department-wide raise
- Input validation (email, salary, name) with custom exceptions
- Data saved to `data/employees.csv` and reloaded on start

## Tech
Java 17+, Maven (optional), no external libraries.

## Architecture
```
Main (console UI)
  -> EmployeeService (business rules, streams)
       -> EmployeeRepository (interface)
            |- InMemoryEmployeeRepository (HashMap)
            '- FileEmployeeRepository (CSV, extends InMemory)
model: Employee, Department   exception: 3 custom exceptions   util: Validator
```

## Run
```bash
./build.sh run          # compile + run tests + start app (no Maven needed)
# or with Maven
mvn clean package && java -jar target/employee-management-system-1.0.0.jar
```

## Project structure
```
src/main/java/com/ems/{Main, model, repository, service, exception, util}
src/test/java/com/ems/EmployeeServiceTest.java
```

## Concepts demonstrated
Encapsulation, abstraction (interface), inheritance, polymorphism, enums, generics, Optional,
Collections (List/Map/TreeMap), Streams & Collectors, Comparable/Comparator, custom exceptions,
try-with-resources/NIO file I/O, switch expressions, text blocks, separation of concerns.

## Future improvements
JDBC/MySQL or Spring Boot REST API, JUnit 5, login roles, pagination.
