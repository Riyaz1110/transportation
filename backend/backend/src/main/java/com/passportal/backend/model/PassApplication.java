package com.passportal.backend.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter // Generates all getter methods
@Setter // Generates all setter methods
@NoArgsConstructor // REQUIRED for JPA
@AllArgsConstructor


@Entity//maps directly to a sql table (ORM)
public class PassApplication {

    @Id//marks this attribute as a primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String studentName;
    private String studentId;
    private String department;
    private String batch;
    private String aadharNumber;
    private String address;

    // Pass Details
    private LocalDate applicationDate;
    private String transportType;
    private String fromStation;
    private String toStation;
    private String duration;

    @Enumerated(EnumType.STRING)//tells db how to store java enum
    private ApplicationStatus status;


    @PrePersist
    protected void onCreate() {
        if (this.applicationDate == null) {
            this.applicationDate = LocalDate.now();
        }
        this.status = ApplicationStatus.PENDING;
    }

}
