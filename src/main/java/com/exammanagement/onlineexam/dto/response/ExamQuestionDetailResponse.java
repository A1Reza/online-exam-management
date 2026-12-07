package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Detailed question assigned to an exam")
public record ExamQuestionDetailResponse(

        Long id,
        BigDecimal points,
        QuestionResponse question

) {
}
