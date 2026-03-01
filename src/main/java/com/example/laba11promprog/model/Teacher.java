package com.example.laba11promprog.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "teachers")
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "full_name")
    private String fullName;


    @JsonIgnore
    @OneToMany(mappedBy = "teacher")
    private List<ClassEntity> classes;

    // Getters and setters omitted

    public void setId(Integer id) {
        this.id = id;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setClasses(List<ClassEntity> classes) {
        this.classes = classes;
    }

    public Integer getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public List<ClassEntity> getClasses() {
        return classes;
    }
}
