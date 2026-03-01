package com.example.laba11promprog;

import com.example.laba11promprog.model.ClassEntity;
import com.example.laba11promprog.model.Subject;
import com.example.laba11promprog.model.Teacher;
import com.example.laba11promprog.repository.ClassRepository;
import com.example.laba11promprog.repository.TeacherRepository;
import com.example.laba11promprog.service.ScheduleService;
import com.example.laba11promprog.controller.ScheduleController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ScheduleServiceTest {

    @Mock
    private ClassRepository classRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @InjectMocks
    private ScheduleService scheduleService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testMoveFirstClassesToLast() {
        String day = "Monday";

        ClassEntity class1 = new ClassEntity();
        class1.setId(1);
        class1.setTime(LocalTime.of(8, 0));

        ClassEntity class2 = new ClassEntity();
        class2.setId(2);
        class2.setTime(LocalTime.of(10, 0));

        List<ClassEntity> mockList = List.of(class1, class2);

        when(classRepository.findByDayOfWeekOrderByTime(day)).thenReturn(mockList);

        scheduleService.moveFirstClassesToLast(day);

        assertEquals(LocalTime.of(10, 0), class1.getTime());
        assertEquals(LocalTime.of(8, 30), class2.getTime());

        verify(classRepository).saveAll(mockList);
    }

    @Test
    void testGetTeachersNotWorking() {
        String day = "Friday";

        Teacher t1 = new Teacher();
        t1.setId(1);
        t1.setFullName("Alice");

        Teacher t2 = new Teacher();
        t2.setId(2);
        t2.setFullName("Bob");

        when(teacherRepository.findAll()).thenReturn(List.of(t1, t2));

        ClassEntity classEntity = new ClassEntity();
        classEntity.setTeacher(t1);

        when(classRepository.findByDayOfWeek(day)).thenReturn(List.of(classEntity));

        List<Teacher> result = scheduleService.getTeachersNotWorking(day);
        assertEquals(1, result.size());
        assertEquals("Bob", result.get(0).getFullName());
    }

    @Test
    void testGetAvailableTimesForDay() {
        String day = "Tuesday";

        ClassEntity c1 = new ClassEntity();
        c1.setTime(LocalTime.of(9, 0));

        ClassEntity c2 = new ClassEntity();
        c2.setTime(LocalTime.of(13, 30));

        when(classRepository.findByDayOfWeek(day)).thenReturn(List.of(c1, c2));

        List<LocalTime> available = scheduleService.getAvailableTimesForDay(day);

        assertFalse(available.contains(LocalTime.of(9, 0)));
        assertFalse(available.contains(LocalTime.of(13, 30)));
        assertEquals(6, available.size());
    }

    @Test
    void testAddClass() {
        Teacher teacher = new Teacher();
        teacher.setId(5);

        when(teacherRepository.findById(5)).thenReturn(Optional.of(teacher));

        LocalTime time = LocalTime.of(9, 0);
        scheduleService.addClass("Wednesday", time, 5, 7, "101");

        ArgumentCaptor<ClassEntity> captor = ArgumentCaptor.forClass(ClassEntity.class);
        verify(classRepository).save(captor.capture());

        ClassEntity saved = captor.getValue();
        assertEquals("Wednesday", saved.getDayOfWeek());
        assertEquals(LocalTime.of(9, 0), saved.getTime());
        assertEquals("101", saved.getRoomNumber());
        assertEquals(teacher, saved.getTeacher());
        assertEquals(7, saved.getSubject().getId());
    }

    @Test
    void testGetTeachersByDayAndRoom() {
        String day = "Monday";
        String room = "101";

        Teacher teacher = new Teacher();
        teacher.setId(1);
        teacher.setFullName("John Doe");

        Subject subject = new Subject();
        subject.setId(1);
        subject.setName("Math");

        ClassEntity classEntity = new ClassEntity();
        classEntity.setTeacher(teacher);
        classEntity.setSubject(subject);
        classEntity.setDayOfWeek(day);
        classEntity.setRoomNumber(room);
        classEntity.setTime(LocalTime.of(9, 0));

        when(classRepository.findByDayOfWeekAndRoomNumber(day, room))
                .thenReturn(Collections.singletonList(classEntity));

        List<Object[]> result = scheduleService.getTeachersByDayAndRoom(day, room);

        assertEquals(1, result.size());
        Object[] first = result.get(0);
        assertEquals("John Doe", first[0]);
        assertEquals("Math", first[1]);
    }


    @Test
    void testGetDaysWithClassCount() {
        ClassEntity c1 = new ClassEntity();
        c1.setDayOfWeek("Monday");

        ClassEntity c2 = new ClassEntity();
        c2.setDayOfWeek("Monday");

        ClassEntity c3 = new ClassEntity();
        c3.setDayOfWeek("Tuesday");

        when(classRepository.findAll()).thenReturn(Arrays.asList(c1, c2, c3));

        List<String> days = scheduleService.getDaysWithClassCount(2);

        assertEquals(1, days.size());
        assertEquals("Monday", days.get(0));
    }

    @Test
    void testGetDaysWithClassroomCount() {
        ClassEntity c1 = new ClassEntity();
        c1.setDayOfWeek("Monday");
        c1.setRoomNumber("101");

        ClassEntity c2 = new ClassEntity();
        c2.setDayOfWeek("Monday");
        c2.setRoomNumber("102");

        ClassEntity c3 = new ClassEntity();
        c3.setDayOfWeek("Tuesday");
        c3.setRoomNumber("101");

        ClassEntity c4 = new ClassEntity();
        c4.setDayOfWeek("Tuesday");
        c4.setRoomNumber("101");

        when(classRepository.findAll()).thenReturn(Arrays.asList(c1, c2, c3, c4));

        List<String> days = scheduleService.getDaysWithClassroomCount(2);

        assertEquals(1, days.size());
        assertEquals("Monday", days.get(0));
    }

//    @Test
//    void testGetAllClasses() {
//        ClassEntity c1 = new ClassEntity();
//        ClassEntity c2 = new ClassEntity();
//
//        when(classRepository.findAll()).thenReturn(Arrays.asList(c1, c2));
//
//        List<ClassEntity> result = scheduleService.getAllClasses();
//
//        assertEquals(2, result.size());
//    }
}
