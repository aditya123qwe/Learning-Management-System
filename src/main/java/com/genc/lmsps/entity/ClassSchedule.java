package com.genc.lmsps.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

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
    @NotBlank(message = "Course code is required")
    @Size(min = 3, max = 20, message = "Course code must be between 3 and 20 characters")
    @Pattern(
            regexp = "^[A-Z0-9-]+$",
            message = "Course code can contain only uppercase letters, numbers, and hyphens"
    )
    private String courseCode;

    @NotBlank(message = "Course name is required")
    @Size(min = 3, max = 150, message = "Course name must be between 3 and 150 characters")
    @Pattern(
            regexp = "^[\\p{L}0-9 .,'()&-]+$",
            message = "Course name contains invalid characters"
    )
    private String courseName;

    @Column(nullable = false)
    @NotBlank(message = "Faculty name is required")
    @Size(min = 3, max = 100, message = "Faculty name must be between 3 and 100 characters")
    @Pattern(
            regexp = "^[\\p{L} .'-]+$",
            message = "Faculty name can contain only letters, spaces, apostrophes, periods, and hyphens"
    )
    private String facultyName;

    @NotBlank(message = "Room number is required")
    @Size(min = 1, max = 20, message = "Room number must be between 1 and 20 characters")
    @Pattern(
            regexp = "^[A-Za-z0-9\\s/-]+$",
            message = "Room number can contain only letters, numbers, spaces, hyphens, and slashes"
    )
    private String roomNumber;

    @Column(nullable = false)
    @NotBlank(message = "Day of week is required")
    @Pattern(
            regexp = "^(Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday)$",
            message = "Day of week must be a valid day"
    )
    private String dayOfWeek;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @NotBlank(message = "Semester is required")
    private String semester;

}
