package com.genc.lmsps.repository;

import com.genc.lmsps.entity.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, Long> {
    List<ClassSchedule> findByCourseCode(String courseCode);
    List<ClassSchedule> findByFacultyName(String facultyName);
    List<ClassSchedule> findByDayOfWeek(String dayOfWeek);
    List<ClassSchedule> findByRoomNumber(String roomNumber);
}

