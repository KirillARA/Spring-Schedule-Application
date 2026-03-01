package com.example.laba11promprog.repository;

import com.example.laba11promprog.model.ClassEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ClassRepository extends JpaRepository<ClassEntity, Integer> {
    List<ClassEntity> findByDayOfWeekOrderByTime(String dayOfWeek);

    List<ClassEntity> findByDayOfWeekAndRoomNumber(String dayOfWeek, String roomNumber);

    List<ClassEntity> findByDayOfWeek(String dayOfWeek);


}
