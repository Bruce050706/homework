package com.university.score.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_name", nullable = false, length = 100)
    private String courseName;

    @Column(name = "course_code", length = 20, unique = true)
    private String courseCode;

    @Column(precision = 3, scale = 1)
    private BigDecimal credit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User teacher;

    @Column(length = 20)
    private String semester;

    @Column(name = "class_hour")
    private Integer classHour;

    // 新增字段
    @Column(name = "course_type", nullable = false, length = 20)
    private String courseType = "REQUIRED";

    @Column(name = "usual_ratio", precision = 3, scale = 2)
    private BigDecimal usualRatio = new BigDecimal("0.3");

    @Column(name = "exam_ratio", precision = 3, scale = 2)
    private BigDecimal examRatio = new BigDecimal("0.7");

    public Course() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public BigDecimal getCredit() { return credit; }
    public void setCredit(BigDecimal credit) { this.credit = credit; }
    public User getTeacher() { return teacher; }
    public void setTeacher(User teacher) { this.teacher = teacher; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public Integer getClassHour() { return classHour; }
    public void setClassHour(Integer classHour) { this.classHour = classHour; }
    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }
    public BigDecimal getUsualRatio() { return usualRatio; }
    public void setUsualRatio(BigDecimal usualRatio) { this.usualRatio = usualRatio; }
    public BigDecimal getExamRatio() { return examRatio; }
    public void setExamRatio(BigDecimal examRatio) { this.examRatio = examRatio; }
}