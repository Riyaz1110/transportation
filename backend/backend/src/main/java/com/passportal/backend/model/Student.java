package com.passportal.backend.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Student {

    @Id
    @Column(length = 12) // e.g., "1234567890"
    private String studentId; // This will be the username

    private String password; // This will be stored ENCODED

    private String role; // We'll set this to "ROLE_STUDENT"

    public Student(String studentId, String password, String role) {
        this.studentId = studentId;
        this.password = password;
        this.role = role;
    }
}
