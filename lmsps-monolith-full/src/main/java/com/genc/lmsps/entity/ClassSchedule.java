package com.genc.lmsps.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

/**
 * A scheduled class session: which course, which faculty,
 * which room, on which day and at what time.
 */
@Entity
@Table(name = "class_schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long scheduleId;

    @Column(nullable = false)
    private String courseCode;

    private String courseName;

    @Column(nullable = false)
    private String facultyName;

    private String roomNumber;

    @Column(nullable = false)
    private String dayOfWeek;  // e.g. "MONDAY"

    private LocalTime startTime;
    private LocalTime endTime;
    private String semester;
}

