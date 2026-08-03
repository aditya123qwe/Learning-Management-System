package com.genc.lmsps.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A course offered by the institution.
 * courseCode must be unique (e.g. "CS101").
 */
@Entity
@Table(name = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;

    @Column(unique = true, nullable = false)
    private String courseCode;   // e.g. "CS101"

    @Column(nullable = false)
    private String courseName;   // e.g. "Introduction to Computer Science"

    private Integer credits;     // credit hours
    private Integer maxCapacity; // max students
    private String prerequisites;
    private String description;
}

