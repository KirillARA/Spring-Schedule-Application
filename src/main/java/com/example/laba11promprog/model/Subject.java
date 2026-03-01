package com.example.laba11promprog.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "subjects")
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @JsonIgnore
    @OneToMany(mappedBy = "subject")
    private List<ClassEntity> classes;

    // Getters and setters omitted

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<ClassEntity> getClasses() {
        return classes;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setClasses(List<ClassEntity> classes) {
        this.classes = classes;
    }
}
