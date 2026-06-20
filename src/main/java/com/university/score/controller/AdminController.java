package com.university.score.controller;

import com.university.score.entity.Course;
import com.university.score.entity.Score;
import com.university.score.entity.User;
import com.university.score.repository.CourseRepository;
import com.university.score.repository.UserRepository;
import com.university.score.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ScoreService scoreService;

    @GetMapping("/students")
    public ResponseEntity<List<User>> getAllStudents() {
        return ResponseEntity.ok(userRepository.findAllStudents());
    }

    @GetMapping("/teachers")
    public ResponseEntity<List<User>> getAllTeachers() {
        return ResponseEntity.ok(userRepository.findAllTeachers());
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseRepository.findAll());
    }

    @GetMapping("/scores/student/{studentId}")
    public ResponseEntity<List<Score>> getScoresByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(scoreService.getScoresByStudentId(studentId));
    }

    @GetMapping("/scores/course/{courseId}")
    public ResponseEntity<List<Score>> getScoresByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(scoreService.getScoresByCourseId(courseId));
    }
}