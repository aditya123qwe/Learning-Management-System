package com.genc.lmsps.repository;

import com.genc.lmsps.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<AttendanceRecord, Long> {
    List<AttendanceRecord> findByStudentId(Long studentId);
    List<AttendanceRecord> findByCourseCode(String courseCode);
    List<AttendanceRecord> findByStudentIdAndCourseCode(Long studentId, String courseCode);
    List<AttendanceRecord> findByClassDate(LocalDate date);
    List<AttendanceRecord> findByAttendanceStatus(AttendanceRecord.AttendanceStatus status);

    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.studentId = :studentId AND a.courseCode = :courseCode AND a.attendanceStatus = 'PRESENT'")
    long countPresentByStudentAndCourse(Long studentId, String courseCode);

    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.studentId = :studentId AND a.courseCode = :courseCode")
    long countTotalByStudentAndCourse(Long studentId, String courseCode);
}

