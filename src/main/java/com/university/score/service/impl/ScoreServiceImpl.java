package com.university.score.service.impl;

import com.university.score.entity.Course;
import com.university.score.entity.Score;
import com.university.score.entity.User;
import com.university.score.repository.CourseRepository;
import com.university.score.repository.ScoreRepository;
import com.university.score.service.GradeCalculator;
import com.university.score.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class ScoreServiceImpl implements ScoreService {

    @Autowired
    private ScoreRepository scoreRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public List<Score> getScoresByStudentId(Long studentId) {
        return scoreRepository.findByStudentIdWithCourse(studentId);
    }

    @Override
    public List<Score> getScoresByCourseId(Long courseId) {
        return scoreRepository.findByCourseIdWithDetails(courseId);
    }

    @Override
    public Score getScoreByStudentAndCourse(Long studentId, Long courseId) {
        return scoreRepository.findByStudentIdAndCourseId(studentId, courseId);
    }

    @Override
    @Transactional
    public Score saveOrUpdateScore(Long courseId, Long studentId, BigDecimal usualScore, BigDecimal examScore) {
        Score score = scoreRepository.findByStudentIdAndCourseId(studentId, courseId);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("课程不存在"));

        if (score == null) {
            score = new Score();
            User student = new User();
            student.setId(studentId);
            score.setStudent(student);
            score.setCourse(course);
        }

        score.setUsualScore(usualScore);
        score.setExamScore(examScore);

        // 计算总评和绩点
        BigDecimal finalScore = GradeCalculator.calculateFinalScore(
                usualScore, examScore, course.getCourseType(),
                course.getUsualRatio(), course.getExamRatio());
        score.setFinalScore(finalScore);
        score.setGradePoint(GradeCalculator.scoreToGpa(finalScore));

        return scoreRepository.save(score);
    }

    @Override
    public Map<String, Object> getStudentStatistics(Long studentId) {
        List<Score> scores = getScoresByStudentId(studentId);
        BigDecimal totalWeightedScore = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        BigDecimal totalGpa = BigDecimal.ZERO;
        int count = 0;

        for (Score s : scores) {
            Course course = s.getCourse();
            if (course != null) {
                BigDecimal credit = course.getCredit();
                totalCredit = totalCredit.add(credit);
                if (s.getFinalScore() != null) {
                    totalWeightedScore = totalWeightedScore.add(s.getFinalScore().multiply(credit));
                }
                if (s.getGradePoint() != null) {
                    totalGpa = totalGpa.add(s.getGradePoint());
                }
                count++;
            }
        }

        BigDecimal weightedAverage = totalCredit.compareTo(BigDecimal.ZERO) > 0 ?
                totalWeightedScore.divide(totalCredit, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal averageGpa = count > 0 ?
                totalGpa.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        Map<String, Object> stats = new HashMap<>();
        stats.put("weightedAverage", weightedAverage);
        stats.put("averageGpa", averageGpa);
        stats.put("totalCredit", totalCredit);
        return stats;
    }
}