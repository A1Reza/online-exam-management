package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Request to update points of a question in an exam")
public record UpdateExamQuestionPointsRequest(

        @Schema(
                description = "New points for this exam-question association",
                example = "7.25"
        )
        @NotNull(message = "Points are required")
        @DecimalMin(
                value = "0.01",
                message = "Question points must be greater than zero"
        )
        @Digits(
                integer = 8,
                fraction = 2,
                message = "Points must have at most 8 integer digits and 2 decimal places"
        )
        BigDecimal points

) {
}
