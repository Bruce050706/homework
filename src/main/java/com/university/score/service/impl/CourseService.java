package com.university.score.service;

import com.university.score.entity.Course;
import java.util.List;

public interface CourseService {
    List<Course> getCoursesByTeacherId(Long teacherId);
}