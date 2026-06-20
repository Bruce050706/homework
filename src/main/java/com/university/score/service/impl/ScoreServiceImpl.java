package com.university.score.service.impl;   // 必须是这样，不能错

import com.university.score.entity.Score;
import com.university.score.repository.ScoreRepository;
import com.university.score.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service    // 这个注解绝对不能少
public class ScoreServiceImpl implements ScoreService {

    @Autowired
    private ScoreRepository scoreRepository;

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
}