package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Question assigned to an exam")
public record ExamQuestionResponse(

        Long id,
        Long examId,
        Long questionId,
        BigDecimal points

) {
}
