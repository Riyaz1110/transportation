package com.passportal.backend.repository;

import com.passportal.backend.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, String> {
    // This lets us find a student by their ID (username)
    Optional<Student> findByStudentId(String studentId);
}