package com.studentmanagement.repository;

import com.studentmanagement.model.Student;
import java.util.List;

public interface StudentRepository {
    Student addStudent(Student student);

    List<Student> getAllStudents();

    Student getStudentById(int id);

    boolean updateStudent(Student student);

    boolean deleteStudent(int id);
}
