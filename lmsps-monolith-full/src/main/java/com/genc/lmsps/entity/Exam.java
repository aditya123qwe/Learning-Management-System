package com.genc.lmsps.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * A scheduled exam for a course.
 * examType: MID, FINAL, QUIZ, LAB
 */
@Entity
@Table(name = "exams")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long examId;

    @Column(nullable = false)
    private String courseCode;

    private String courseName;
    private LocalDate examDate;
    private String examType;    // MID, FINAL, QUIZ, LAB
    private Double totalMarks;
    private String examVenue;
    private String invigilator;
}

