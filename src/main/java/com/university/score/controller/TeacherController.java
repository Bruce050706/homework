package com.university.score.controller;

import com.university.score.entity.Course;
import com.university.score.entity.Score;
import com.university.score.entity.User;
import com.university.score.repository.UserRepository;
import com.university.score.service.CourseService;
import com.university.score.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
// 临时注释掉类上的权限注解，以便测试
// @PreAuthorize("hasRole('TEACHER')")
public class TeacherController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getMyCourses(@AuthenticationPrincipal User currentUser) {
        printAuthInfo();
        return ResponseEntity.ok(courseService.getCoursesByTeacherId(currentUser.getId()));
    }

    @GetMapping("/scores/{courseId}")
    public ResponseEntity<List<Score>> getCourseScores(@PathVariable Long courseId) {
        printAuthInfo();
        return ResponseEntity.ok(scoreService.getScoresByCourseId(courseId));
    }

    @PostMapping("/scores")
    public ResponseEntity<?> addOrUpdateScore(@RequestBody Map<String, Object> data) {
        printAuthInfo();
        System.out.println("=== Teacher addOrUpdateScore called ===");
        System.out.println("Request data: " + data);

        Long courseId = Long.valueOf(data.get("courseId").toString());

        Long studentId = null;
        if (data.containsKey("studentId") && data.get("studentId") != null) {
            studentId = Long.valueOf(data.get("studentId").toString());
        } else if (data.containsKey("username")) {
            String username = data.get("username").toString();
            System.out.println("Looking up student with username: " + username);
            User student = userRepository.findByUsername(username);
            if (student == null) {
                System.out.println("Student not found: " + username);
                return ResponseEntity.badRequest().body(Map.of("message", "学号不存在"));
            }
            studentId = student.getId();
            System.out.println("Found student id: " + studentId);
        } else {
            return ResponseEntity.badRequest().body(Map.of("message", "缺少学生ID或学号"));
        }

        BigDecimal usualScore = data.get("usualScore") != null ?
                new BigDecimal(data.get("usualScore").toString()) : BigDecimal.ZERO;
        BigDecimal examScore = data.get("examScore") != null ?
                new BigDecimal(data.get("examScore").toString()) : null;

        Score saved = scoreService.saveOrUpdateScore(courseId, studentId, usualScore, examScore);
        System.out.println("Score saved: " + saved.getId());
        return ResponseEntity.ok(saved);
    }

    private void printAuthInfo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            System.out.println("Current user: " + auth.getName());
            System.out.println("Authorities: " + auth.getAuthorities());
        }
    }
}