package com.example.laba11promprog.service;

import com.example.laba11promprog.model.ClassEntity;
import com.example.laba11promprog.model.Subject;
import com.example.laba11promprog.model.Teacher;
import com.example.laba11promprog.repository.ClassRepository;
import com.example.laba11promprog.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ScheduleService {
    private static final Logger logger = LoggerFactory.getLogger(ScheduleService.class);
    private final ClassRepository classRepository;
    private final TeacherRepository teacherRepository;

    public ScheduleService(ClassRepository classRepository, TeacherRepository teacherRepository) {
        this.classRepository = classRepository;
        this.teacherRepository = teacherRepository;
    }

    public void moveFirstClassesToLast(String day) {
        logger.info("Начинаем перенос занятий на {}", day);
        List<ClassEntity> classes = classRepository.findByDayOfWeekOrderByTime(day);
        if (classes.size() < 2) {
            logger.warn("В расписании нет занятий на {}, либо всего одно занятие", day);
            //System.out.println("Недостаточно занятий в " + day + " для перемещения.");
            return;
        }
        // Найдём занятия с самым ранним и самым поздним временем
        ClassEntity earliest = classes.stream()
                .min((a, b) -> a.getTime().compareTo(b.getTime()))
                .orElseThrow();

        LocalTime latestTime = classes.stream()
                .map(ClassEntity::getTime)
                .max(LocalTime::compareTo)
                .orElseThrow();

        // Сохраняем id самого раннего
        Integer earliestId = earliest.getId();

        // Устанавливаем ему самое позднее время
        earliest.setTime(latestTime);

        // Все остальные занятия смещаем назад на 90 минут
        for (ClassEntity c : classes) {
            if (!c.getId().equals(earliestId)) {
                LocalTime newTime = c.getTime().minusMinutes(90);
                if (newTime.isBefore(LocalTime.MIDNIGHT)) {
                    newTime = LocalTime.MIDNIGHT;
                }
                c.setTime(newTime);
            }
        }

        classRepository.saveAll(classes);
        logger.info("Занятия обновлены на {}", day);
        //System.out.println("Занятия обновлены на " + day);
    }

    public List<Object[]> getTeachersByDayAndRoom(String day, String room) {
        List<ClassEntity> classes = classRepository.findByDayOfWeekAndRoomNumber(day, room);
        logger.info("Был выполнен GET-запрос на вывод преподавателей, работающих в {} в {}", day, room);
        return classes.stream()
                .map(c -> new Object[]{c.getTeacher().getFullName(), c.getSubject().getName()})
                .toList();
    }

    public List<Teacher> getTeachersNotWorking(String day) {
        List<Teacher> allTeachers = teacherRepository.findAll();
        List<Teacher> workingTeachers = classRepository.findByDayOfWeek(day).stream()
                .map(ClassEntity::getTeacher)
                .distinct()
                .toList();
        logger.info("Был выполнен GET-запрос на вывод преподавателей, неработающих в {}", day);

        return allTeachers.stream()
                .filter(t -> !workingTeachers.contains(t))
                .toList();
    }

    public List<String> getDaysWithClassCount(int count) {
        logger.info("Был выполнен GET-запрос на вывод дней с {} занятиями", count);
        return classRepository.findAll().stream()
                .collect(Collectors.groupingBy(ClassEntity::getDayOfWeek, Collectors.counting()))
                .entrySet().stream()
                .filter(e -> e.getValue() == count)
                .map(Map.Entry::getKey)
                .toList();
    }

    public List<String> getDaysWithClassroomCount(int count) {
        logger.info("Был выполнен GET-запрос на вывод дней с {} аудиториями", count);
        return classRepository.findAll().stream()
                .collect(Collectors.groupingBy(ClassEntity::getDayOfWeek,
                        Collectors.mapping(ClassEntity::getRoomNumber, Collectors.toSet())))
                .entrySet().stream()
                .filter(e -> e.getValue().size() == count)
                .map(Map.Entry::getKey)
                .toList();
    }

    public Map<String, List<ClassEntity>> getAllClasses() {
        logger.info("Был выполнен Get-запрос на получение всего расписания");
        return classRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        ClassEntity::getDayOfWeek,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparing(ClassEntity::getTime)) // сортировка по времени
                                        .collect(Collectors.toList())
                        )
                ));
    }

//    public List<String> getAvailableStartTimes(String day) {
//        return classTimeRepository.findAvailableTimesByDay(day).stream()
//                .map(ct -> String.format("%02d:%02d", ct.getStartTime().getHour(), ct.getStartTime().getMinute()))
//                .toList();
//    }

    public List<LocalTime> getAvailableTimesForDay(String day) {
        List<LocalTime> allSlots = List.of(
                LocalTime.of(7, 30),
                LocalTime.of(9, 0),
                LocalTime.of(10, 30),
                LocalTime.of(12, 0),
                LocalTime.of(13, 30),
                LocalTime.of(15, 0),
                LocalTime.of(16, 30),
                LocalTime.of(18, 0)
        );

        List<LocalTime> occupied = classRepository.findByDayOfWeek(day).stream()
                .map(ClassEntity::getTime)
                .map(t -> t.withSecond(0).withNano(0))  // <- нормализация времени
                .toList();

        return allSlots.stream()
                .filter(slot -> occupied.stream()
                        .noneMatch(taken -> taken.equals(slot)))
                .toList();
    }



    public void addClass(String day, LocalTime time, int teacherId, int subjectId, String roomNumber) {
        LocalTime normalizedTime = time.withSecond(0).withNano(0); // 💡 ключевой момент

        ClassEntity newClass = new ClassEntity();
        newClass.setDayOfWeek(day);
        newClass.setTime(normalizedTime); // сохраняем нормализованное время
        newClass.setRoomNumber(roomNumber);

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Преподаватель не найден"));

        Subject subject = new Subject();
        subject.setId(subjectId); // или получи полный объект через findById

        newClass.setTeacher(teacher);
        newClass.setSubject(subject);

        classRepository.save(newClass);
        logger.info("Был выполнен POST-запрос на добаввление нового занятия на {}", day);
    }

    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    public List<Subject> getAllSubjects() {
        return classRepository.findAll().stream()
                .map(ClassEntity::getSubject)
                .distinct()
                .toList();
    }
}

