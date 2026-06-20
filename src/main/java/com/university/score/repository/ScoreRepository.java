package com.university.score.repository;

import com.university.score.entity.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScoreRepository extends JpaRepository<Score, Long> {
    List<Score> findByStudentId(Long studentId);
    List<Score> findByCourseId(Long courseId);
    Score findByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("SELECT s FROM Score s JOIN FETCH s.course WHERE s.student.id = :studentId")
    List<Score> findByStudentIdWithCourse(@Param("studentId") Long studentId);

    @Query("SELECT s FROM Score s JOIN FETCH s.student JOIN FETCH s.course WHERE s.course.id = :courseId")
    List<Score> findByCourseIdWithDetails(@Param("courseId") Long courseId);
}