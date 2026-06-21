package com.university.score.service;

import com.university.score.entity.Score;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ScoreService {
    List<Score> getScoresByStudentId(Long studentId);
    List<Score> getScoresByCourseId(Long courseId);
    Score getScoreByStudentAndCourse(Long studentId, Long courseId);
    Score saveOrUpdateScore(Long courseId, Long studentId, BigDecimal usualScore, BigDecimal examScore);
    Map<String, Object> getStudentStatistics(Long studentId);
}