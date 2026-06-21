package com.university.score.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class GradeCalculator {

    /**
     * 根据课程类型和成绩计算总评成绩
     */
    public static BigDecimal calculateFinalScore(BigDecimal usualScore, BigDecimal examScore,
                                                 String courseType, BigDecimal usualRatio, BigDecimal examRatio) {
        if (usualScore == null) return BigDecimal.ZERO;
        if ("ELECTIVE".equals(courseType)) {
            return usualScore.setScale(1, RoundingMode.HALF_UP);
        } else {
            BigDecimal exam = (examScore != null) ? examScore : BigDecimal.ZERO;
            BigDecimal usualPart = usualScore.multiply(usualRatio);
            BigDecimal examPart = exam.multiply(examRatio);
            return usualPart.add(examPart).setScale(1, RoundingMode.HALF_UP);
        }
    }

    /**
     * 百分制分数转绩点 (4.0制)
     */
    public static BigDecimal scoreToGpa(BigDecimal score) {
        if (score == null) return BigDecimal.ZERO;
        double s = score.doubleValue();
        if (s >= 90) return new BigDecimal("4.0");
        if (s >= 85) return new BigDecimal("3.7");
        if (s >= 80) return new BigDecimal("3.3");
        if (s >= 75) return new BigDecimal("3.0");
        if (s >= 70) return new BigDecimal("2.7");
        if (s >= 65) return new BigDecimal("2.3");
        if (s >= 60) return new BigDecimal("2.0");
        return BigDecimal.ZERO;
    }
}