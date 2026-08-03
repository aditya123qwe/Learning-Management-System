package com.genc.lmsps.service;

import com.genc.lmsps.entity.ClassSchedule;
import com.genc.lmsps.repository.ClassScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ScheduleService {

    private final ClassScheduleRepository scheduleRepository;

    public ClassSchedule createSchedule(ClassSchedule schedule) {

        validateTimeRange(schedule);

        validateRoomConflict(schedule, null);

        return scheduleRepository.save(schedule);
    }

    public List<ClassSchedule> getAllSchedules()                    { return scheduleRepository.findAll(); }
    public Optional<ClassSchedule> getScheduleById(Long id)        { return scheduleRepository.findById(id); }
    public List<ClassSchedule> getSchedulesByCourse(String code)   { return scheduleRepository.findByCourseCode(code); }
    public List<ClassSchedule> getSchedulesByFaculty(String name)  { return scheduleRepository.findByFacultyName(name); }
    public List<ClassSchedule> getSchedulesByDay(String day)       { return scheduleRepository.findByDayOfWeek(day); }

    
    public ClassSchedule updateSchedule(Long id, ClassSchedule updated) {

        validateTimeRange(updated);

        validateRoomConflict(updated, id);

        return scheduleRepository.findById(id).map(s -> {

            s.setCourseCode(updated.getCourseCode());
            s.setCourseName(updated.getCourseName());
            s.setFacultyName(updated.getFacultyName());
            s.setRoomNumber(updated.getRoomNumber());
            s.setDayOfWeek(updated.getDayOfWeek());
            s.setStartTime(updated.getStartTime());
            s.setEndTime(updated.getEndTime());
            s.setSemester(updated.getSemester());

            return scheduleRepository.save(s);

        }).orElseThrow(() ->
                new RuntimeException("Schedule not found: " + id));
    }

    public void deleteSchedule(Long id) { scheduleRepository.deleteById(id); }

    private boolean isTimeConflict(ClassSchedule a, ClassSchedule b) {
        if (a.getStartTime() == null || a.getEndTime() == null) return false;
        if (b.getStartTime() == null || b.getEndTime() == null) return false;
        return b.getStartTime().isBefore(a.getEndTime()) && b.getEndTime().isAfter(a.getStartTime());
    }

    private void validateTimeRange(ClassSchedule schedule) {
        if (schedule.getStartTime() == null || schedule.getEndTime() == null) {
            return;
        }

        if (!schedule.getStartTime().isBefore(schedule.getEndTime())) {
            throw new RuntimeException(
                    "Start time must be earlier than end time");
        }
    }

    private void validateRoomConflict(ClassSchedule schedule, Long excludeId) {

        List<ClassSchedule> conflicts = scheduleRepository
                .findByRoomNumber(schedule.getRoomNumber())
                .stream()
                .filter(s -> s.getDayOfWeek()
                        .equalsIgnoreCase(schedule.getDayOfWeek()))
                .filter(s -> excludeId == null || !s.getScheduleId().equals(excludeId))
                .filter(s -> isTimeConflict(s, schedule))
                .toList();

        if (!conflicts.isEmpty()) {
            throw new RuntimeException(
                    "Room " + schedule.getRoomNumber()
                            + " already booked at this time on "
                            + schedule.getDayOfWeek());
        }
    }

}

