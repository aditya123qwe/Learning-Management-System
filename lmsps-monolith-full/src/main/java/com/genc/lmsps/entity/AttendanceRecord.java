package com.genc.lmsps.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * One attendance entry for a student in a course on a given date.
 * attendanceStatus: PRESENT, ABSENT, LATE, EXCUSED
 */
@Entity
@Table(name = "attendance_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attendanceId;

    @Column(nullable = false)
    private Long studentId;

    private String studentName;  // populated from Student entity

    @Column(nullable = false)
    private String courseCode;

    @Column(nullable = false)
    private LocalDate classDate;

    @Enumerated(EnumType.STRING)
    private AttendanceStatus attendanceStatus = AttendanceStatus.PRESENT;

    private String remarks;

    public enum AttendanceStatus {
        PRESENT, ABSENT, LATE, EXCUSED
    }
}

