package com.genc.lmsps.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * An exam result for a student.
 * Grade and GPA are computed automatically when marks are recorded.
 * resultStatus moves from PROVISIONAL -> PUBLISHED.
 */
@Entity
@Table(name = "exam_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long resultId;

    @Column(nullable = false)
    private Long studentId;

    private String studentName;  // populated from Student entity

    @Column(nullable = false)
    private String courseCode;

    private Double marksObtained;
    private Double maxMarks;
    private String grade;   // A+, A, B+, B, C, D, F
    private Double gpa;     // 4.0 scale

    @Enumerated(EnumType.STRING)
    private ResultStatus resultStatus = ResultStatus.PROVISIONAL;

    private String remarks;

    public enum ResultStatus {
        PROVISIONAL, PUBLISHED, REEVALUATION
    }
}

