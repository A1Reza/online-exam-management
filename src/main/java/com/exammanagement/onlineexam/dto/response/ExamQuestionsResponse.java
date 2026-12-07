package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Exam questions and total points")
public record ExamQuestionsResponse(

        Long examId,
        Long courseId,
        Integer totalQuestions,
        BigDecimal totalPoints,
        List<ExamQuestionDetailResponse> questions

) {
}
