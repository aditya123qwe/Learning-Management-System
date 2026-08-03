package com.genc.lmsps.repository;

import com.genc.lmsps.entity.InstructorCourseAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstructorCourseAssignmentRepository extends JpaRepository<InstructorCourseAssignment, Long> {
    List<InstructorCourseAssignment> findByTeacherId(String teacherId);
    List<InstructorCourseAssignment> findByTeacherIdIgnoreCase(String teacherId);
}

