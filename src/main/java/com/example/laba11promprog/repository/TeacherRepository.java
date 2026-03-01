package com.example.laba11promprog.repository;

import com.example.laba11promprog.model.Teacher;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TeacherRepository extends JpaRepository<Teacher, Integer> {
    //List<Teacher> findAll();
}

