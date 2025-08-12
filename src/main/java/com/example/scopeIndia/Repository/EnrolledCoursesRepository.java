package com.example.scopeIndia.Repository;

import com.example.scopeIndia.Model.Courses;
import com.example.scopeIndia.Model.EnrolledCourses;
import com.example.scopeIndia.Model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrolledCoursesRepository extends JpaRepository<EnrolledCourses,Long> {


    boolean existsByStudentAndCourses(Student student, Courses course);


    List<EnrolledCourses> findAllById(Long id);

    List<EnrolledCourses> findAllByStudentId(Long studnetId);
}
