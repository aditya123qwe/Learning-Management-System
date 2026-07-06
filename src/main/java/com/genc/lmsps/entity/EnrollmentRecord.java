package com.genc.lmsps.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "enrollment_records",
        uniqueConstraints = @UniqueConstraint(name = "uk_student_course", columnNames = {"studentId", "courseCode"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long enrollmentId;

    private Long studentId;
    private String courseCode;
}

