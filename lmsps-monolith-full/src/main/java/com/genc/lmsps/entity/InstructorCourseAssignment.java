package com.genc.lmsps.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Links an instructor (by teacherId) to a course code.
 * Used so instructors can view "my courses" after login.
 */
@Entity
@Table(
        name = "instructor_course_assignments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"teacherId", "courseCode"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstructorCourseAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    @NotBlank
    @Size(max = 20)
    private String teacherId;

    @Column(nullable = false, length = 20)
    @NotBlank
    @Size(max = 20)
    private String courseCode;
}

