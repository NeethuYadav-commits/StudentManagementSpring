package com.studentmanagement.service;

import com.studentmanagement.model.Student;
import com.studentmanagement.repository.StudentRepository;
import java.util.List;
import java.util.regex.Pattern;

public class StudentServiceImpl implements StudentService {
    private static final int MIN_AGE = 16;
    private static final int MAX_AGE = 100;
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$"
    );

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        if (studentRepository == null) {
            throw new IllegalArgumentException("StudentRepository must not be null.");
        }
        this.studentRepository = studentRepository;
    }

    @Override
    public Student addStudent(Student student) {
        validateStudent(student);
        validateUniqueEmail(student.getEmail(), null);
        return studentRepository.addStudent(student);
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.getAllStudents();
    }

    @Override
    public Student getStudentById(int id) {
        return studentRepository.getStudentById(id);
    }

    @Override
    public boolean updateStudent(Student student) {
        validateStudent(student);
        validateUniqueEmail(student.getEmail(), student.getId());
        return studentRepository.updateStudent(student);
    }

    @Override
    public boolean deleteStudent(int id) {
        return studentRepository.deleteStudent(id);
    }

    private void validateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null.");
        }
        if (student.getFullName() == null || student.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name must not be empty.");
        }
        if (student.getEmail() == null || student.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email must not be empty.");
        }
        if (!EMAIL_PATTERN.matcher(student.getEmail()).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + student.getEmail());
        }
        if (student.getCourse() == null || student.getCourse().isBlank()) {
            throw new IllegalArgumentException("Course must not be empty.");
        }
        if (student.getAge() < MIN_AGE || student.getAge() > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Age must be between " + MIN_AGE + " and " + MAX_AGE + "."
            );
        }
    }

    private void validateUniqueEmail(String email, Integer excludedStudentId) {
        String normalizedEmail = email.trim();
        List<Student> existingStudents = studentRepository.getAllStudents();
        for (Student existing : existingStudents) {
            if (excludedStudentId != null && existing.getId() == excludedStudentId) {
                continue;
            }
            if (existing.getEmail() != null
                    && existing.getEmail().trim().equalsIgnoreCase(normalizedEmail)) {
                throw new IllegalArgumentException("Email already exists: " + email);
            }
        }
    }
}
