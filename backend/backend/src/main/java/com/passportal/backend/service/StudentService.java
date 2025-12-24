package com.passportal.backend.service;

import com.passportal.backend.model.Student;
import com.passportal.backend.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public Student registerStudent(String studentId, String rawPassword) throws Exception {
        // Check if student ID already exists
        if (studentRepository.findByStudentId(studentId).isPresent()) {
            throw new Exception("Student ID already exists");
        }

        // Encode the password
        String encodedPassword = passwordEncoder.encode(rawPassword);

        // Create new student
        Student newStudent = new Student(studentId, encodedPassword, "ROLE_STUDENT");

        return studentRepository.save(newStudent);
    }
}