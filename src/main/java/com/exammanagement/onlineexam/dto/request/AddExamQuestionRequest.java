package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Request to add a question to an exam")
public record AddExamQuestionRequest(

        @Schema(
                description = "Question ID from the teacher question bank",
                example = "15"
        )
        @NotNull(message = "Question ID is required")
        @Positive(message = "Question ID must be positive")
        Long questionId,

        @Schema(
                description = "Points assigned to the question in this exam",
                example = "5.50"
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
