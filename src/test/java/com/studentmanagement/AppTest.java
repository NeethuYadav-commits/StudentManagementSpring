package com.studentmanagement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.studentmanagement.model.Student;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.repository.StudentRepositoryImpl;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.service.StudentServiceImpl;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class AppTest {
    private StudentRepository studentRepository;
    private StudentService studentService;

    @Before
    public void setUp() {
        studentRepository = new StudentRepositoryImpl();
        studentService = new StudentServiceImpl(studentRepository);
    }

    @Test
    public void testAddStudentsAndAutoGenerateIds() {
        Student first = studentService.addStudent(
                new Student(0, "Alice Johnson", "alice@example.com", "Computer Science", 20));
        Student second = studentService.addStudent(
                new Student(999, "Bob Smith", "bob@example.com", "Mathematics", 22));

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals("Alice Johnson", first.getFullName());
        assertEquals("Bob Smith", second.getFullName());
    }

    @Test
    public void testGetStudentById() {
        Student added = studentService.addStudent(
                new Student(0, "Alice Johnson", "alice@example.com", "Computer Science", 20));

        Student found = studentService.getStudentById(added.getId());
        assertNotNull(found);
        assertEquals(added.getId(), found.getId());
        assertEquals("alice@example.com", found.getEmail());

        assertNull(studentService.getStudentById(999));
    }

    @Test
    public void testGetAllStudentsReturnsCopy() {
        studentService.addStudent(
                new Student(0, "Alice Johnson", "alice@example.com", "Computer Science", 20));
        studentService.addStudent(
                new Student(0, "Bob Smith", "bob@example.com", "Mathematics", 22));

        List<Student> students = studentService.getAllStudents();
        assertEquals(2, students.size());

        students.clear();
        assertEquals(2, studentService.getAllStudents().size());
    }

    @Test
    public void testUpdateStudentDetails() {
        Student added = studentService.addStudent(
                new Student(0, "Alice Johnson", "alice@example.com", "Computer Science", 20));

        Student updated = new Student(
                added.getId(), "Alice M. Johnson", "alice.m@example.com", "Data Science", 21);
        assertTrue(studentService.updateStudent(updated));

        Student fetched = studentService.getStudentById(added.getId());
        assertNotNull(fetched);
        assertEquals("Alice M. Johnson", fetched.getFullName());
        assertEquals("alice.m@example.com", fetched.getEmail());
        assertEquals("Data Science", fetched.getCourse());
        assertEquals(21, fetched.getAge());

        Student nonExistent = new Student(999, "Ghost User", "ghost@example.com", "Physics", 25);
        assertFalse(studentService.updateStudent(nonExistent));
    }

    @Test
    public void testDeleteStudent() {
        Student first = studentService.addStudent(
                new Student(0, "Alice Johnson", "alice@example.com", "Computer Science", 20));
        Student second = studentService.addStudent(
                new Student(0, "Bob Smith", "bob@example.com", "Mathematics", 22));

        assertTrue(studentService.deleteStudent(first.getId()));
        assertNull(studentService.getStudentById(first.getId()));
        assertEquals(1, studentService.getAllStudents().size());
        assertEquals(second.getId(), studentService.getAllStudents().get(0).getId());

        assertFalse(studentService.deleteStudent(first.getId()));
        assertFalse(studentService.deleteStudent(999));
    }

    @Test
    public void testRejectInvalidEmailAddresses() {
        String[] invalidEmails = {
            null,
            "",
            "   ",
            "plainaddress",
            "missing@domain",
            "missing-at.example.com",
            "user@example..com",
            "user@.com",
            "user name@example.com"
        };

        for (String email : invalidEmails) {
            try {
                studentService.addStudent(new Student(0, "Test User", email, "CS", 20));
                fail("Expected IllegalArgumentException for email: " + email);
            } catch (IllegalArgumentException expected) {
                // expected validation failure
            }
        }
    }

    @Test
    public void testAgeValidationBoundaries() {
        Student minAge = studentService.addStudent(
                new Student(0, "Young Student", "young@example.com", "CS", 16));
        Student maxAge = studentService.addStudent(
                new Student(0, "Senior Student", "senior@example.com", "CS", 100));
        assertEquals(16, minAge.getAge());
        assertEquals(100, maxAge.getAge());

        int[] invalidAges = {0, 15, 101, -5};
        for (int age : invalidAges) {
            try {
                studentService.addStudent(
                        new Student(0, "Invalid Age", "age" + age + "@example.com", "CS", age));
                fail("Expected IllegalArgumentException for age: " + age);
            } catch (IllegalArgumentException expected) {
                // expected validation failure
            }
        }
    }

    @Test
    public void testPreventDuplicateEmailAddresses() {
        Student alice = studentService.addStudent(
                new Student(0, "Alice Johnson", "alice@example.com", "Computer Science", 20));
        studentService.addStudent(
                new Student(0, "Bob Smith", "bob@example.com", "Mathematics", 22));

        try {
            studentService.addStudent(
                    new Student(0, "Alice Duplicate", "ALICE@EXAMPLE.COM", "Physics", 21));
            fail("Expected IllegalArgumentException for duplicate email on add");
        } catch (IllegalArgumentException expected) {
            // expected duplicate email failure
        }

        try {
            studentService.updateStudent(
                    new Student(alice.getId(), "Alice Johnson", "BOB@EXAMPLE.COM", "CS", 20));
            fail("Expected IllegalArgumentException for duplicate email on update");
        } catch (IllegalArgumentException expected) {
            // expected duplicate email failure
        }
    }

    @Test
    public void testAllowStudentToRetainOwnEmailDuringUpdate() {
        Student alice = studentService.addStudent(
                new Student(0, "Alice Johnson", "alice@example.com", "Computer Science", 20));

        Student updatedSameCase = new Student(
                alice.getId(), "Alice Johnson", "alice@example.com", "Software Engineering", 20);
        assertTrue(studentService.updateStudent(updatedSameCase));
        assertEquals("Software Engineering", studentService.getStudentById(alice.getId()).getCourse());

        Student updatedDifferentCase = new Student(
                alice.getId(), "Alice Johnson", "ALICE@EXAMPLE.COM", "Artificial Intelligence", 21);
        assertTrue(studentService.updateStudent(updatedDifferentCase));
        assertEquals("Artificial Intelligence", studentService.getStudentById(alice.getId()).getCourse());
        assertEquals(21, studentService.getStudentById(alice.getId()).getAge());
    }
}
