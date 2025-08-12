package com.example.scopeIndia.Controller;

import com.example.scopeIndia.Model.Courses;
import com.example.scopeIndia.Model.Student;
import com.example.scopeIndia.Repository.CourseRepository;
import com.example.scopeIndia.Service.Userservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    Userservice userservice;

    @Autowired
    CourseRepository courseRepository;

    @GetMapping("/search")
    public ResponseEntity<List<Courses>>search (@RequestParam("term") String term){
       List<Courses> results= courseRepository.findByCourseNameContaining(term);
        return ResponseEntity.ok(results);

    }



    }





