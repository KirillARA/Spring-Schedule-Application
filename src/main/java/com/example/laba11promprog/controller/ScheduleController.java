package com.example.laba11promprog.controller;

import com.example.laba11promprog.model.ClassEntity;
import com.example.laba11promprog.model.Subject;
import com.example.laba11promprog.model.Teacher;
import com.example.laba11promprog.service.ScheduleService;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {
    private static final Logger logger = LoggerFactory.getLogger(ScheduleController.class);


    private final ScheduleService service;

    public ScheduleController(ScheduleService service) {
        this.service = service;
    }

    @PostMapping("/move-first-to-last")
    public String moveFirstClass(@RequestParam String day) {
        logger.info("Поступил POST-запрос: переместить занятия на {}", day);
        service.moveFirstClassesToLast(day);
        return "Выполнено";
    }

    @GetMapping("/teachers")
    public List<Object[]> getTeachersInDayAndRoom(@RequestParam String day, @RequestParam String room) {
        logger.info("Поступил GET-запрос: вывести преподавателей, проводящих занятия в {} в аудитории {}", day, room);
        return service.getTeachersByDayAndRoom(day, room);
    }

    @GetMapping("/free-teachers")
    public List<Teacher> getTeachersNotWorking(@RequestParam String day) {
        logger.info("Поступил GET-запрос: вывести преподавателей, у которых нет занятий в {}", day);
        return service.getTeachersNotWorking(day);
    }

    @GetMapping("/class-days")
    public List<String> getDaysWithClassesCount(@RequestParam int count) {
        logger.info("Поступил GET-запрос: вывести дни, в которые проводится {} занятий", count);
        return service.getDaysWithClassCount(count);
    }

    @GetMapping("/room-days")
    public List<String> getDaysWithRoomCount(@RequestParam int count) {
        logger.info("Поступил GET-запрос: вывести дни, в которые используется {} аудиторий", count);
        return service.getDaysWithClassroomCount(count);
    }

    @GetMapping("/all")
    public Map<String, List<ClassEntity>> getAllSchedule() {
        logger.info("Поступил GET-запрос на получение всего расписания");
        return service.getAllClasses();
    }

    @GetMapping("/available-times")
    public List<String> getAvailableTimes(@RequestParam String day) {
        logger.info("Поступил POST-запрос на добавление нового занятия, начат поиск свободного времени");
        return service.getAvailableTimesForDay(day).stream()
                .map(time -> time.toString()) // или time.format(DateTimeFormatter.ofPattern("HH:mm"))
                .toList();
    }

    @PostMapping("/add-class")
    public String addClass(
            @RequestParam String day,
            @RequestParam String time, // в формате "HH:mm"
            @RequestParam int teacherId,
            @RequestParam int subjectId,
            @RequestParam String room
    ) {
        LocalTime parsedTime = LocalTime.parse(time);
        service.addClass(day, parsedTime, teacherId, subjectId, room);
        return "Занятие добавлено";
    }

    @GetMapping("/teachers/all")
    public List<Teacher> getAllTeachers() {
        return service.getAllTeachers();
    }

    @GetMapping("/subjects/all")
    public List<Subject> getAllSubjects() {
        return service.getAllSubjects();
    }
}
