package com.university.score.controller;

import com.university.score.entity.Course;
import com.university.score.entity.Score;
import com.university.score.entity.User;
import com.university.score.service.CourseService;
import com.university.score.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private ScoreService scoreService;

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getMyCourses(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(courseService.getCoursesByTeacherId(currentUser.getId()));
    }

    @GetMapping("/scores/{courseId}")
    public ResponseEntity<List<Score>> getCourseScores(@PathVariable Long courseId) {
        return ResponseEntity.ok(scoreService.getScoresByCourseId(courseId));
    }
}