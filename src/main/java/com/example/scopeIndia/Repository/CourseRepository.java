package com.example.scopeIndia.Repository;

import com.example.scopeIndia.Model.Courses;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Courses,Long> {

    public List<Courses> findByCourseNameContaining(String courseName);
}
