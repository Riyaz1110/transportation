package com.passportal.backend.controller;

import com.passportal.backend.model.PassApplication;
import com.passportal.backend.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor // Lombok annotation
public class AdminController {

    private final ApplicationService applicationService; // Made final, @Autowired removed

    @GetMapping("/applications")
    public List<PassApplication> viewAllApplications() {
        return applicationService.getPendingApplications();
    }

    @PutMapping("/applications/{id}/approve")
    public ResponseEntity<String> approveApplication(@PathVariable Long id) {
        return applicationService.approveApplication(id)
                .map(app -> ResponseEntity.ok("Application " + id + " approved successfully."))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/applications/{id}/reject")
    public ResponseEntity<String> rejectApplication(@PathVariable Long id) {
        return applicationService.rejectApplication(id)
                .map(app -> ResponseEntity.ok("Application " + id + " rejected successfully."))
                .orElse(ResponseEntity.notFound().build());
    }
}