package com.studentmanagement.config;

import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.repository.StudentRepositoryImpl;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.service.StudentServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public StudentRepository studentRepository() {
        return new StudentRepositoryImpl();
    }

    @Bean
    public StudentService studentService(StudentRepository studentRepository) {
        return new StudentServiceImpl(studentRepository);
    }
}
