# Student Management System (Spring Core)

A clean, **console-based** Student Management System built with **Java 11** and **Spring Framework 5.3.39** using pure Java-based configuration.

> **Important Notes**
> - This is a **console-based application** (no web UI or REST API).
> - Student records are stored in an **in-memory `ArrayList`** (`StudentRepositoryImpl`), so data is cleared when the application exits.
> - This project does **not** use a database or **Spring Boot**.

---

## Project Overview

This project demonstrates layered architecture and core Spring Framework concepts—without Spring Boot or XML configuration—by managing student records (`id`, `fullName`, `email`, `course`, `age`) through a repository layer, a service layer with validation, and a Java-configured Spring IoC container.

---

## Technologies Used

| Technology | Version | Purpose |
|---|---|---|
| **Java** | 11 | Core programming language |
| **Spring Framework (`spring-context`)** | 5.3.39 | IoC container, Java configuration, dependency injection |
| **Maven** | 3.x | Build automation and dependency management |
| **JUnit** | 4.11 | Unit testing |

---

## Features

- **Add Student** — Creates a new student record with an automatically generated unique ID starting from `1`.
- **View All Students** — Returns and displays a defensive copy of the stored student list so callers cannot mutate repository state directly.
- **Search Student by ID** — Finds and displays a student by ID, or returns `null` if not found.
- **Update Student** — Updates an existing student's details and returns `true`, or returns `false` if the ID does not exist.
- **Delete Student** — Removes a student by ID and returns `true`, or returns `false` if the ID does not exist.

---

## Input Validation & Duplicate Email Prevention

All validation is enforced in `StudentServiceImpl` and throws `IllegalArgumentException` when violated:

- **Student object** must not be `null`.
- **Full name** must not be `null` or blank.
- **Email** must not be `null`, blank, or malformed (validated against a standard email regex).
- **Course** must not be `null` or blank.
- **Age** must be between **16 and 100** (inclusive).
- **Duplicate email prevention** — Email addresses must be unique **case-insensitively** across all students (e.g., `ALICE@EXAMPLE.COM` conflicts with `alice@example.com`).
- **Self-email retention on update** — During an update, a student is allowed to keep their own existing email address (case-insensitively).

---

## Spring Core Architecture

The application uses pure Java-based Spring configuration with no XML files and no Spring Boot auto-configuration:

- **Java Configuration (`@Configuration`)** — `AppConfig` defines the application's Spring configuration.
- **Spring Beans (`@Bean`)** — `AppConfig` registers:
  - `StudentRepository` → returns `new StudentRepositoryImpl()`
  - `StudentService` → accepts `StudentRepository` and returns `new StudentServiceImpl(studentRepository)`
- **Constructor Dependency Injection** — `StudentServiceImpl` receives its `StudentRepository` dependency through its constructor (and rejects a `null` repository).
- **IoC Container** — `App` bootstraps the container with `AnnotationConfigApplicationContext(AppConfig.class)` inside a `try`-with-resources block, retrieves the `StudentService` bean, executes all CRUD demonstrations, and cleanly closes the context.

---

## Project Folder Structure

```text
StudentManagementSpring/
├── .gitignore
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── studentmanagement/
    │               ├── App.java
    │               ├── config/
    │               │   └── AppConfig.java
    │               ├── model/
    │               │   └── Student.java
    │               ├── repository/
    │               │   ├── StudentRepository.java
    │               │   └── StudentRepositoryImpl.java
    │               └── service/
    │                   ├── StudentService.java
    │                   └── StudentServiceImpl.java
    └── test/
        └── java/
            └── com/
                └── studentmanagement/
                    └── AppTest.java
```

---

## Build Instructions

Compile the project from the `StudentManagementSpring` root directory:

```bash
mvn clean compile
```

---

## Test Instructions

Run the JUnit 4.11 unit test suite:

```bash
mvn test
```

The test suite in `src/test/java/com/studentmanagement/AppTest.java` uses a fresh `StudentRepositoryImpl` and `StudentServiceImpl` for each test and verifies:

1. Adding students and automatic ID generation
2. Searching students by ID (found and not found)
3. Retrieving all students (including defensive copy behavior)
4. Updating student details (existing and non-existent IDs)
5. Deleting students (existing, repeated, and non-existent IDs)
6. Rejecting invalid email addresses
7. Age validation boundaries (`16`–`100` accepted; out-of-range rejected)
8. Preventing duplicate email addresses (case-insensitive on add and update)
9. Allowing a student to retain their own email during update

### Test Results

```text
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

*(9 passed, 0 failures, 0 errors, 0 skipped)*

---

## Running the Application

### Option 1: Run from a Java IDE

1. Open or import `StudentManagementSpring` as a **Maven project** in your IDE (e.g., IntelliJ IDEA, Eclipse, or VS Code with the Java and Maven extensions).
2. Wait for the IDE to load and resolve Maven dependencies from `pom.xml` (ensure the project SDK is set to **Java 11**).
3. Open `src/main/java/com/studentmanagement/App.java`.
4. Run the `main` method of `com.studentmanagement.App` (e.g., right-click `App.java` → **Run 'App.main()'**).

### Option 2: Run with Maven

This command has been verified with the current `pom.xml`:

```bash
mvn compile exec:java -Dexec.mainClass="com.studentmanagement.App"
```

*(In Windows PowerShell, quote the property flag: `mvn compile exec:java "-Dexec.mainClass=com.studentmanagement.App"`.)*

### Sample Console Output

```text
=== Adding Students ===
Added: Student{id=1, fullName='Alice Johnson', email='alice.johnson@example.com', course='Computer Science', age=20}
Added: Student{id=2, fullName='Bob Smith', email='bob.smith@example.com', course='Mathematics', age=22}

=== All Students ===
Student{id=1, fullName='Alice Johnson', email='alice.johnson@example.com', course='Computer Science', age=20}
Student{id=2, fullName='Bob Smith', email='bob.smith@example.com', course='Mathematics', age=22}

=== Searching for Student with ID 1 ===
Found: Student{id=1, fullName='Alice Johnson', email='alice.johnson@example.com', course='Computer Science', age=20}

=== Updating Student Course ===
Updated student with ID 1 -> Student{id=1, fullName='Alice Johnson', email='alice.johnson@example.com', course='Software Engineering', age=20}

=== Deleting Student with ID 2 ===
Deleted student with ID 2.

=== Remaining Students ===
Student{id=1, fullName='Alice Johnson', email='alice.johnson@example.com', course='Software Engineering', age=20}
```
