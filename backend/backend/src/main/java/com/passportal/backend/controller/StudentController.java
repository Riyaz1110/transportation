package com.passportal.backend.controller;

import com.passportal.backend.model.PassApplication;
import com.passportal.backend.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final ApplicationService applicationService;

    @PostMapping("/apply")
    public PassApplication applyForPass(@RequestBody PassApplication application,
                                        Authentication authentication) {

        // Get the student ID from the logged-in user
        String studentId = authentication.getName();

        // Securely set the student ID on the application object
        application.setStudentId(studentId);

        return applicationService.submitApplication(application);
    }

    @GetMapping("/status")
    public ResponseEntity<PassApplication> getApplicationStatus(Authentication authentication) {
        // This method was already correct
        String studentId = authentication.getName();
        Optional<PassApplication> app = applicationService.getLatestApplicationByStudentId(studentId);
        return app.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}