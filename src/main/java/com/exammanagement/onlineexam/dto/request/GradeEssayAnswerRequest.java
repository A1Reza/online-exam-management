package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Request to grade an essay answer")
public record GradeEssayAnswerRequest(

        @NotNull(message = "Awarded points are required")
        @DecimalMin(
                value = "0.00",
                message = "Awarded points cannot be negative"
        )
        @Digits(
                integer = 8,
                fraction = 2,
                message = "Points must have at most 2 decimal places"
        )
        @Schema(
                description = "Points awarded by the teacher",
                example = "3.50"
        )
        BigDecimal awardedPoints

) {
}
