package com.genc.lmsps.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A student registered in the institution.
 * Separate from AppUser — a student gets an AppUser created automatically at enrollment.
 */
@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;

    @Column(unique = true, nullable = false)
    private String rollNumber;

    @Column(nullable = false)
    private String fullName;

    private String program;   // e.g. "Computer Science"
    private Integer semester; // 1 to 12

    @Enumerated(EnumType.STRING)
    private EnrollmentStatus enrollmentStatus = EnrollmentStatus.ACTIVE;

    public enum EnrollmentStatus {
        ACTIVE, GRADUATED, DROPPED, ON_LEAVE
    }
}

