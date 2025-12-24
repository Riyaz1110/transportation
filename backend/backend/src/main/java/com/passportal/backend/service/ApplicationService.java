package com.passportal.backend.service;

import com.passportal.backend.model.ApplicationStatus;
import com.passportal.backend.model.PassApplication;
import com.passportal.backend.repository.PassApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final PassApplicationRepository passApplicationRepository;

    /**
     * For the student to submit a new form
     */
    public PassApplication submitApplication(PassApplication application) {
        return passApplicationRepository.save(application);
    }

    /**
     * For the admin to get all applications
     */
    public List<PassApplication> getAllApplications() {
        return passApplicationRepository.findAll();
    }

    /**
     * For the admin to get only pending applications
     */
    public List<PassApplication> getPendingApplications() {
        return passApplicationRepository.findByStatus(ApplicationStatus.PENDING);
    }

    /**
     * For the admin to approve an application
     */
    public Optional<PassApplication> approveApplication(Long id) {
        return passApplicationRepository.findById(id).map(app -> {
            app.setStatus(ApplicationStatus.APPROVED);
            return passApplicationRepository.save(app);
        });
    }

    /**
     * For the admin to reject an application
     */
    public Optional<PassApplication> rejectApplication(Long id) {
        return passApplicationRepository.findById(id).map(app -> {
            app.setStatus(ApplicationStatus.REJECTED);
            return passApplicationRepository.save(app);
        });
    }

    /**
     * For a student to check their own status
     */
    public Optional<PassApplication> getLatestApplicationByStudentId(String studentId) {
        return passApplicationRepository.findFirstByStudentIdOrderByApplicationDateDesc(studentId);
    }
}