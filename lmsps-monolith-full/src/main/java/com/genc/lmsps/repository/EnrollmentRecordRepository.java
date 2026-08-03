package com.genc.lmsps.repository;

import com.genc.lmsps.entity.EnrollmentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRecordRepository extends JpaRepository<EnrollmentRecord, Long> {
    List<EnrollmentRecord> findByStudentId(Long studentId);
    List<EnrollmentRecord> findByCourseCode(String courseCode);
    List<EnrollmentRecord> findByCourseCodeIgnoreCase(String courseCode);
    boolean existsByStudentIdAndCourseCode(Long studentId, String courseCode);
    long deleteByStudentId(Long studentId);
}

