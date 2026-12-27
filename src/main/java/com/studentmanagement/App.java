package com.studentmanagement;

import com.studentmanagement.config.AppConfig;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.StudentService;
import java.util.List;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class)) {
            StudentService studentService = context.getBean(StudentService.class);

            // 1. Add two students
            System.out.println("=== Adding Students ===");
            Student student1 = studentService.addStudent(
                    new Student(0, "Alice Johnson", "alice.johnson@example.com", "Computer Science", 20));
            System.out.println("Added: " + student1);

            Student student2 = studentService.addStudent(
                    new Student(0, "Bob Smith", "bob.smith@example.com", "Mathematics", 22));
            System.out.println("Added: " + student2);

            // 2. Display all students
            System.out.println("\n=== All Students ===");
            printStudents(studentService.getAllStudents());

            // 3. Search for a student using ID
            int searchId = student1.getId();
            System.out.println("\n=== Searching for Student with ID " + searchId + " ===");
            Student foundStudent = studentService.getStudentById(searchId);
            if (foundStudent != null) {
                System.out.println("Found: " + foundStudent);
            } else {
                System.out.println("Student with ID " + searchId + " was not found.");
            }

            // 4. Update a student's course
            System.out.println("\n=== Updating Student Course ===");
            Student updatedStudent = new Student(
                    student1.getId(),
                    student1.getFullName(),
                    student1.getEmail(),
                    "Software Engineering",
                    student1.getAge()
            );
            boolean updated = studentService.updateStudent(updatedStudent);
            if (updated) {
                System.out.println("Updated student with ID " + updatedStudent.getId()
                        + " -> " + studentService.getStudentById(updatedStudent.getId()));
            } else {
                System.out.println("Failed to update student with ID " + updatedStudent.getId() + ".");
            }

            // 5. Delete a student using ID
            int deleteId = student2.getId();
            System.out.println("\n=== Deleting Student with ID " + deleteId + " ===");
            boolean deleted = studentService.deleteStudent(deleteId);
            if (deleted) {
                System.out.println("Deleted student with ID " + deleteId + ".");
            } else {
                System.out.println("Failed to delete student with ID " + deleteId + ".");
            }

            // 6. Display the remaining students
            System.out.println("\n=== Remaining Students ===");
            printStudents(studentService.getAllStudents());
        }
    }

    private static void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        for (Student student : students) {
            System.out.println(student);
        }
    }
}
