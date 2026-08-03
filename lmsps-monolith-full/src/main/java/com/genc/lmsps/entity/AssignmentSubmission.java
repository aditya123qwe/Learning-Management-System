package com.genc.lmsps.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * A student's submission for an assignment.
 * plagiarismScore is simulated (0-30%).
 * Instructor can evaluate it and set marks + feedback.
 */
@Entity
@Table(name = "assignment_submissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long submissionId;

    @Column(nullable = false)
    private Long studentId;

    private String studentName;

    @Column(nullable = false)
    private String courseCode;

    @Column(nullable = false)
    private String assignmentTitle;

    @Column(length = 5000)
    private String submissionContent;

    private String fileName;
    private String fileType;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String fileData;

    @Transient
    @JsonProperty("hasFile")
    public boolean isHasFile() {
        return fileData != null && !fileData.isEmpty();
    }

    private LocalDateTime submittedAt;

    @Enumerated(EnumType.STRING)
    private SubmissionStatus submissionStatus = SubmissionStatus.SUBMITTED;

    private Double plagiarismScore; // simulated 0-30
    private String feedback;
    private Double marks;

    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }

    public enum SubmissionStatus {
        SUBMITTED, LATE, EVALUATED, RESUBMIT
    }
}

