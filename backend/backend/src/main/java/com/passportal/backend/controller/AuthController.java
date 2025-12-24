package com.passportal.backend.controller;

import com.passportal.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final StudentService studentService;

    @PostMapping("/register")
    public ResponseEntity<String> registerStudent(@RequestBody Map<String, String> registrationRequest) {
        try {
            String studentId = registrationRequest.get("studentId");
            String password = registrationRequest.get("password");

            if (studentId == null || password == null ||
                    studentId.isBlank() || password.isBlank() ||
                    !studentId.matches("\\d{12}")) {

                return ResponseEntity.badRequest()
                        .body("Invalid student ID or password.");
            }


            studentService.registerStudent(studentId, password);
            return ResponseEntity.status(HttpStatus.CREATED).body("Student registered successfully!");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}