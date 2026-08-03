package com.genc.lmsps.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * A learning resource (PDF, slide, video link, etc.) uploaded for a course.
 * fileData is Base64-encoded content stored in DB.
 * It is excluded from list responses (write-only) to avoid huge payloads.
 */
@Entity
@Table(name = "course_materials")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long materialId;

    @Column(nullable = false)
    private String courseCode;

    @Column(nullable = false)
    private String title;

    @Column(length = 5000)
    private String content;

    private String contentType; // PDF, VIDEO, SLIDE, LINK
    private String fileName;
    private String fileType;

    // Base64 file — never serialized in list responses
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String fileData;

    private LocalDateTime uploadedAt;
    private String uploadedBy;
    private Integer version = 1;

    @Transient
    @JsonProperty("hasFile")
    public boolean isHasFile() {
        return fileData != null && !fileData.isEmpty();
    }

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
}

