package com.genc.lmsps.repository;

import com.genc.lmsps.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByRollNumber(String rollNumber);
    List<Student> findByProgram(String program);
    List<Student> findByEnrollmentStatus(Student.EnrollmentStatus status);
    boolean existsByRollNumber(String rollNumber);
}

