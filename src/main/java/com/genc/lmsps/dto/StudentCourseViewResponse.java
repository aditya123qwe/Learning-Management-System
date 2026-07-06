package com.genc.lmsps.dto;

import java.util.List;

public record StudentCourseViewResponse(StudentResponse student, List<CourseResponse> courses) {}

