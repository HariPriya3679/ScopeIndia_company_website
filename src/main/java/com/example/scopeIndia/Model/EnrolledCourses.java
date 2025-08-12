package com.example.scopeIndia.Model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
import java.util.Optional;

@Entity
public class EnrolledCourses {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne()
    private Student student;

    @ManyToOne()
    private Courses courses;

    @CreationTimestamp
    private Date dateEntrolled;

    public Date getDateEntrolled() {
        return dateEntrolled;
    }

    public void setDateEntrolled(Date dateEntrolled) {
        this.dateEntrolled = dateEntrolled;
    }

    public Courses getCourses() {
        return courses;
    }

    public void setCourses(Courses courses) {
        this.courses = courses;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


}
