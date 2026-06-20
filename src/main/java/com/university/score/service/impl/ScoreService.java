package com.university.score.service;

import com.university.score.entity.Score;
import java.util.List;

public interface ScoreService {
    List<Score> getScoresByStudentId(Long studentId);
    List<Score> getScoresByCourseId(Long courseId);
    Score getScoreByStudentAndCourse(Long studentId, Long courseId);
}