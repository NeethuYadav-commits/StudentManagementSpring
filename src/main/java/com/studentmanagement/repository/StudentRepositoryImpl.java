package com.studentmanagement.repository;

import com.studentmanagement.model.Student;
import java.util.ArrayList;
import java.util.List;

public class StudentRepositoryImpl implements StudentRepository {
    private final List<Student> students = new ArrayList<>();
    private int nextId = 1;

    @Override
    public Student addStudent(Student student) {
        if (student == null) {
            return null;
        }
        student.setId(nextId++);
        students.add(student);
        return student;
    }

    @Override
    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    @Override
    public Student getStudentById(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;
    }

    @Override
    public boolean updateStudent(Student student) {
        if (student == null) {
            return false;
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == student.getId()) {
                students.set(i, student);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean deleteStudent(int id) {
        return students.removeIf(student -> student.getId() == id);
    }
}
