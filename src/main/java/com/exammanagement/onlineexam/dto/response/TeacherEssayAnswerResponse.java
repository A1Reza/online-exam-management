package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Essay answer details for teacher review")
public record TeacherEssayAnswerResponse(

        Long examQuestionId,

        Long questionId,

        String questionTitle,

        String questionText,

        BigDecimal maxPoints,

        String essayAnswer,

        BigDecimal awardedPoints

) {
}
