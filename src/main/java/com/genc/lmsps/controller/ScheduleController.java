package com.genc.lmsps.controller;

import com.genc.lmsps.entity.ClassSchedule;
import com.genc.lmsps.service.ScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ScheduleController {

    private final ScheduleService scheduleService;


    @PostMapping("/schedules")
    public ResponseEntity<?> createClassSchedule(
            @Valid @RequestBody ClassSchedule schedule) {

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(scheduleService.createSchedule(schedule));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/schedules")
    public ResponseEntity<List<ClassSchedule>> getAllSchedules() {
        return ResponseEntity.ok(scheduleService.getAllSchedules());
    }

    @GetMapping("/schedules/{id}")
    public ResponseEntity<?> getScheduleById(@PathVariable Long id) {
        return scheduleService.getScheduleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/schedules/course/{courseCode}")
    public ResponseEntity<List<ClassSchedule>> getSchedulesByCourse(@PathVariable String courseCode) {
        return ResponseEntity.ok(scheduleService.getSchedulesByCourse(courseCode));
    }

    @GetMapping("/schedules/faculty/{facultyName}")
    public ResponseEntity<List<ClassSchedule>> getSchedulesByFaculty(@PathVariable String facultyName) {
        return ResponseEntity.ok(scheduleService.getSchedulesByFaculty(facultyName));
    }

    @GetMapping("/schedules/day/{day}")
    public ResponseEntity<List<ClassSchedule>> getSchedulesByDay(@PathVariable String day) {
        return ResponseEntity.ok(scheduleService.getSchedulesByDay(day));
    }

    @PutMapping("/schedules/{id}")
    public ResponseEntity<?> updateSchedule(@PathVariable Long id, @RequestBody ClassSchedule schedule) {
        try {
            return ResponseEntity.ok(scheduleService.updateSchedule(id, schedule));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/schedules/{id}")
    public ResponseEntity<?> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return ResponseEntity.ok(Map.of("message", "Schedule deleted successfully"));
    }
}

