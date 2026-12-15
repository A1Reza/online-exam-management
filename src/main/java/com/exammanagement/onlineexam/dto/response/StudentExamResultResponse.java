package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.ExamAttemptStatus;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Final result of a fully graded exam attempt")
public record StudentExamResultResponse(

        Long attemptId,

        Long examId,

        ExamAttemptStatus status,

        BigDecimal awardedPoints,

        BigDecimal maxPoints,

        BigDecimal percentage

) {
}
