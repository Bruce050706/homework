package com.university.score.controller;

import com.university.score.entity.Score;
import com.university.score.entity.User;
import com.university.score.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<Score>> getMyScores(@AuthenticationPrincipal User currentUser) {
        List<Score> scores = scoreService.getScoresByStudentId(currentUser.getId());
        return ResponseEntity.ok(scores);
    }

    @GetMapping("/student")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<List<Score>> getScoresByStudentId(@RequestParam Long studentId) {
        return ResponseEntity.ok(scoreService.getScoresByStudentId(studentId));
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<List<Score>> getScoresByCourseId(@PathVariable Long courseId) {
        return ResponseEntity.ok(scoreService.getScoresByCourseId(courseId));
    }
}