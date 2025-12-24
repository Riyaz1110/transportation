package com.passportal.backend.repository;

import com.passportal.backend.model.ApplicationStatus;
import com.passportal.backend.model.PassApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional; // <-- Make sure this is imported

@Repository
public interface PassApplicationRepository extends JpaRepository<PassApplication, Long> {

    List<PassApplication> findByStatus(ApplicationStatus status);

    // This was already here, but make sure it is
    List<PassApplication> findByStudentId(String studentId);

    // --- ADD THIS NEW METHOD ---
    // This finds the most recent application for a given student
    Optional<PassApplication> findFirstByStudentIdOrderByApplicationDateDesc(String studentId);
}